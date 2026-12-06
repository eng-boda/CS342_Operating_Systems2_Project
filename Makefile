PWSH := pwsh -NoProfile -ExecutionPolicy Bypass -File

.PHONY: build clear test run prompt package java

build:
	@$(PWSH) tools/ps1/build.ps1

clear:
	@$(PWSH) tools/ps1/clear.ps1

test:
	@$(PWSH) tools/ps1/test.ps1 -TestClass "$(word 2,$(MAKECMDGOALS))"

run:
	@$(PWSH) tools/ps1/run.ps1

prompt:
	@$(PWSH) tools/ps1/prompt.ps1

package:
	@$(PWSH) tools/ps1/package.ps1 -Name "$(word 2,$(MAKECMDGOALS))"

java:
	@$(PWSH) tools/ps1/java.ps1 -Name "$(word 2,$(MAKECMDGOALS))"

# Ignore positional arguments passed to Make
%:
	@:
