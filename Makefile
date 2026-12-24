.DEFAULT_GOAL := check
# Scala CLI commands share a compilation directory.
.NOTPARALLEL:
-include Makefile.local

PORT ?= 3000
IMAGE := anthill:local
TOOLS := anthill-tools:local
SCALA := docker run --rm $(TOOL_ARGS) --user "$$(id -u):$$(id -g)" \
	-e HOME=/tmp -e XDG_CACHE_HOME=/app/.scala-build/cache \
	-v "$(CURDIR):/app" $(TOOLS)
SERVER := docker run --rm --read-only --tmpfs /tmp --cap-drop ALL --security-opt no-new-privileges

.PHONY: tools fmt fmt-check lint test build run health smoke check precommit
tools:
	docker build --target tools -t $(TOOLS) .

fmt: tools
	$(SCALA) fmt . --scalafmt-conf /app/.scalafmt.conf

fmt-check: tools
	$(SCALA) fmt . --scalafmt-conf /app/.scalafmt.conf --check

lint: tools
	$(SCALA) compile . --test --server=false

test: tools
	$(SCALA) test . --server=false --require-tests

build:
	docker build $(BUILD_ARGS) -t $(IMAGE) .

run: build
	$(SERVER) -p 127.0.0.1:$(PORT):3000 $(IMAGE)

health:
	curl -fsS http://127.0.0.1:$(PORT)/health
	@echo

smoke: build
	@set -eu; \
	id=$$($(SERVER) -d -p 127.0.0.1::3000 $(IMAGE)); \
	trap 'docker stop "$$id" >/dev/null' EXIT; \
	address=$$(docker port "$$id" 3000/tcp); \
	for attempt in $$(seq 1 20); do \
		response=$$(curl -s --max-time 2 -o /dev/null -w '%{http_code} %{content_type}' "http://$$address/health") || response=; \
		if [ "$${response%%;*}" = "200 application/json" ]; then \
			echo "GET /health returned 200 application/json"; exit 0; \
		fi; \
		sleep 1; \
	done; \
	echo "Expected 200 application/json, got $${response:-no response}" >&2; \
	docker logs "$$id"; exit 1

check: fmt-check lint test smoke

precommit: fmt check
