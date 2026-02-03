# ADR-0001: Project Structure using Clean Architecture

## Context

This project has a very rich command side containing business rules with different validations and also is very core to
the business, having a more strict and well established project structure can be beneficial to current and future developers
coding in this repository.

## Decision

Decided to use multi-module gradle project using Clean Architecture with domain, application and infrastructure layers.
For now not breaking command and query sides in different "deployables" which can led to over abstractions to simple use cases
like querying accounts or listing transactions. But this can be easily extracted later to a better structure that fits its
nature and provides better performance.