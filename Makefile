.DEFAULT_GOAL := check
# Scala CLI commands share a compilation directory.
.NOTPARALLEL:
-include Makefile.local

PORT ?= 3000
export HTTP_PORT ?= 3000
IMAGE := anthill:local
TOOLS := anthill-tools:local
SCALA := docker run --rm $(TOOL_ARGS) --user "$$(id -u):$$(id -g)" \
	-e HOME=/tmp -e XDG_CACHE_HOME=/app/.scala-build/cache \
	-v "$(CURDIR):/app" $(TOOLS)
# Scala CLI can put its workspace in the cache. SemanticDB paths remain relative to /app.
SCALAFIX := $(SCALA) --power fix . --server=false --built-in=false \
	--scalafix-version 0.14.10 --scalafix-conf /app/.scalafix.conf \
	--scalafix-arg=--sourceroot=/app
SERVER := docker run --rm --read-only --tmpfs /tmp --cap-drop ALL --security-opt no-new-privileges
TRIVY_IMAGE := aquasec/trivy:0.77.0@sha256:6c905f47039ccead7e05e9c452b9a880e02d5a410d7eb6b70fa71fd9f7f54a36
TRIVY := docker run --rm $(TRIVY_ARGS) -v anthill-trivy:/root/.cache/trivy \
	-v "$$scan:/scan:ro" $(TRIVY_IMAGE)
VULN_FLAGS := --scanners vuln --severity HIGH,CRITICAL --ignore-unfixed --exit-code 1 \
	--no-progress --db-repository ghcr.io/aquasecurity/trivy-db:2 \
	--java-db-repository ghcr.io/aquasecurity/trivy-java-db:1

.PHONY: tools fmt fmt-check compile scalafix lint test build run health smoke security check precommit
tools:
	docker build --target tools -t $(TOOLS) .

fmt: tools
	$(SCALA) fmt . --scalafmt-conf /app/.scalafmt.conf

fmt-check: tools
	$(SCALA) fmt . --scalafmt-conf /app/.scalafmt.conf --check

# Report compiler errors before Scala CLI's experimental fix command can obscure them.
compile: tools
	$(SCALA) compile . --test --server=false

scalafix: compile
	$(SCALAFIX)

lint: compile
	$(SCALAFIX) --check

test: tools
	$(SCALA) test . --server=false --require-tests

build:
	docker build $(BUILD_ARGS) -t $(IMAGE) .

run: build
	$(SERVER) -e HTTP_HOST -e HTTP_PORT -e LOG_LEVEL -e LOG_FORMAT \
		-p "127.0.0.1:$(PORT):$$HTTP_PORT" $(IMAGE)

health:
	curl -fsS http://127.0.0.1:$(PORT)/health
	@echo

smoke: build
	@set -eu; \
	id=$$($(SERVER) -d -e LOG_FORMAT=json -p 127.0.0.1::3000 $(IMAGE)); \
	trap 'docker stop "$$id" >/dev/null' EXIT; \
	address=$$(docker port "$$id" 3000/tcp); \
	for attempt in $$(seq 1 20); do \
		response=$$(curl -s --max-time 2 -o /dev/null -w '%{http_code} %{content_type}' "http://$$address/health") || response=; \
		if [ "$${response%%;*}" = "200 application/json" ] && \
			docker logs "$$id" 2>/dev/null | grep -Eq '"event"[[:space:]]*:[[:space:]]*"server[.]started"'; then \
			echo "GET /health returned 200 application/json and the server logged server.started"; exit 0; \
		fi; \
		sleep 1; \
	done; \
	echo "Expected HTTP 200 application/json and a JSON server.started event. HTTP result was $${response:-no response}" >&2; \
	docker logs "$$id"; exit 1

# The assembly loses most Maven metadata. Scan the resolved runtime JARs separately.
security: tools build
	@set -eu; \
	scan=$$(mktemp -d); \
	trap 'rm -rf "$$scan"' EXIT; \
	mkdir "$$scan/jars"; \
	classpath=$$($(SCALA) compile . --server=false --runner=false --print-class-path); \
	printf '%s\n' "$$classpath" | tr ':' '\n' | while read -r path; do \
		case "$$path" in *.jar) cp "$${path#/app/}" "$$scan/jars/" ;; esac; \
	done; \
	set -- "$$scan"/jars/*.jar; \
	test -f "$$1" || { echo "No runtime JARs found" >&2; exit 1; }; \
	echo "Scanning $$# runtime JARs and $(IMAGE)"; \
	docker image save -o "$$scan/image.tar" $(IMAGE); \
	status=0; \
	$(TRIVY) rootfs $(VULN_FLAGS) /scan/jars || status=1; \
	$(TRIVY) image $(VULN_FLAGS) --input /scan/image.tar || status=1; \
	exit $$status

check: fmt-check lint test smoke

precommit: fmt check
