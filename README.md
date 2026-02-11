# Management System — README

> **Compact microservices demo**: Spring Boot microservices (Patient, Billing, Auth, Analytics) with gRPC, Kafka, API Gateway, Docker, and IaC (CloudFormation) .

---

## Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Highlights / Features](#highlights--features)
4. [Tech Stack](#tech-stack)

---

## Overview

This repository contains a modular **Patient Management System** built as a set of  focused microservices. demonstrate real-world patterns (Repository, Service, gRPC clients/servers, Kafka producers/consumers, API Gateway, authentication with JWT) and deployment practices (Docker, ECS, CloudFormation via LocalStack).

The code follows a layered, testable structure so each service can be run independently during development and composed together for integration testing.

---

## Architecture

![Architecture diagram](images/my-photo.png)

**Key components (from diagram):**

- **API Gateway (load-balanced)** — public entry point
- **ECS cluster (private subnets)** hosting microservices:
  - **Patient Service** (HTTP REST + Kafka producer + gRPC client)  
  - **Billing Service** (gRPC server)  
  - **Auth Service** (JWT issuing + DB)  
  - **Analytics Service** (Kafka consumer)
- **MSK (Kafka)** used for event-driven workflows (patient events)
- **RDS** databases for persistent storage (Auth DB, Patient DB)
- **Load balancer / VPC / Security groups** connecting everything in a secure manner

---

## Highlights / Features

- Microservice separation of concerns: patient, billing, auth, analytics
- gRPC for low-latency service-to-service calls (billing)
- Kafka for asynchronous event streaming and analytics
- Dockerized services for consistent local/dev environments
- OpenAPI docs for REST endpoints
- JWT-based authentication integrated with the API gateway
- Integration tests demonstrating end-to-end flows
- Infrastructure as Code (CloudFormation) with LocalStack as simulation for AWS

---

## Tech Stack

- Language: **Java** (Spring Boot)
- Communication: **REST**, **gRPC**, **Kafka**
- Containerization: **Docker**
- Infra: **CloudFormation**, **LocalStack**, **ECS** 
- DB: PostgreSQL


---
