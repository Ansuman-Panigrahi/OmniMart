# OmniMart

**OmniMart** is a modern, multi-vendor e-commerce marketplace designed to bring customers, sellers, and platform administrators together in a unified shopping ecosystem.

The platform consists of three independent applications — Customer, Seller, and Admin — supported by a Java Spring Boot microservices backend.

The project aims to demonstrate enterprise-level full-stack development practices, distributed system design, DevOps automation, cloud deployment, and practical AI/LLM integration.

## Applications

- **Customer Application:** Online shopping experience for browsing products, managing carts and wishlists, placing orders, making payments, and tracking deliveries.
- **Seller Application:** Seller portal for managing stores, products, inventory, orders, sales, and payouts.
- **Admin Application:** Centralized platform management for analytics, customers, sellers, product moderation, orders, payments, refunds, customer support, and business operations.

## Technology Stack

| Category | Technologies |
|---|---|
| Frontend | Angular, TypeScript, Angular Material, Tailwind CSS, Angular Signals, RxJS |
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA, Hibernate |
| Service Communication | Spring `RestClient`, Resilience4j (no Eureka or Spring Cloud Gateway initially) |
| Database | MySQL 8.4 (source of truth), Flyway Community Edition (free migrations) |
| Search | Elasticsearch (development), MySQL FULLTEXT (production) behind a shared interface |
| Caching | Redis |
| Messaging | Apache Kafka |
| File Storage | MySQL BLOB via dedicated Media Service |
| Authentication | JWT, OAuth 2.0, RBAC |
| API Documentation | Springdoc OpenAPI / Swagger UI |
| Payment Integration | Razorpay (test mode initially) |
| Maps & Geolocation | Leaflet, OpenStreetMap, external routing and geocoding services |
| Real-time Updates | HTTP polling and SSE (no WebSockets) |
| AI / LLM | LLM API integration, RAG |

## DevOps & Cloud

- Docker and Docker Compose for containerization and local development.
- GitHub Actions for automated CI/CD pipelines.
- GitHub Container Registry for container image management.
- Kubernetes for container orchestration and deployment.
- AWS for cloud infrastructure, networking, and application hosting.
- AWS Application Load Balancer (ALB) for traffic distribution and routing.
- Centralized logging, monitoring, application health checks, and fault management.
- Automated build, test, containerization, and deployment workflows.

## AI & LLM Integration

- LLM API integration for intelligent application features.
- RAG-based product knowledge and information retrieval.
- AI-assisted customer support and ticket processing.
- AI-powered product discovery and shopping assistance.

## Project Goals

OmniMart is designed as a hands-on, enterprise-oriented full-stack project to explore and implement modern software engineering practices, including:

- Scalable microservices architecture and distributed systems.
- Secure authentication, authorization, and API design.
- Event-driven communication and asynchronous processing.
- Third-party payment, mapping, and geolocation integrations.
- Real-time delivery tracking and notification systems.
- Performance optimization, caching, and fault tolerance.
- Automated testing, CI/CD, and cloud-native deployment.
- Practical AI/LLM integration into business workflows.

---

**OmniMart — Everything. One Marketplace.**