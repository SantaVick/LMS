Learning Management System (LMS)

A scalable microservices-based Learning Management System (LMS) built using Spring Boot, Spring Cloud, Docker, and Keycloak for secure authentication and authorization.

This project demonstrates enterprise-level architecture including API Gateway, centralized configuration, service discovery, and secure role-based access control.

🚀 Tech Stack

Backend: Java 8, Spring Boot

Microservices: Spring Cloud

Security: Keycloak (OIDC, JWT)

API Gateway: Spring Cloud Gateway

Service Discovery: Eureka

Configuration: Spring Cloud Config Server

Database: PostgreSQL / MySQL (customizable)

ORM: JPA / Hibernate

Build Tool: Maven

Containerization: Docker & Docker Compose 


Client (Browser)
       │
       ▼
API Gateway (Spring Cloud Gateway)
       │
 ┌───────────────┬───────────────┬───────────────┐
 ▼               ▼               ▼
User Service   Course Service   Enrollment Service
       │
       ▼
Database (PostgreSQL/MySQL)

Authentication handled by Keycloak
Configuration managed by Config Server
Service registry via Eureka
