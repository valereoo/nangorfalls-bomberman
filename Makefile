# Makefile pembungkus Maven untuk Nangor Blast (IF2010 OOP 2026 - Kelompok C)

MVN := mvn

.PHONY: all compile build run test clean

all: build

compile:
	$(MVN) test-compile

build:
	$(MVN) package -DskipTests

run:
	$(MVN) compile exec:java

test:
	$(MVN) test

clean:
	$(MVN) clean
