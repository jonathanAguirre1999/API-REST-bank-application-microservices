# Bank Application API - Microservices

This project is a REST API for managing clients and bank accounts, developed in Java 11 with Spring Boot 2 under a microservices architecture.

## Project Structure (Monorepo)

The ecosystem is divided into two independent microservices:
* Client Service (Port 8001): Manages the creation, editing, and deletion of clients (inheriting from the Person entity).
* Account Service (Port 8000): Manages bank accounts, transaction logging (deposits and withdrawals), and report generation.

## Technical Details
* Technologies: Java 11, Spring Boot 2, Spring Data JPA.
* Synchronous Communication: Implemented using RestTemplate to enrich the transaction report on port 8000 by querying the client's name from port 8001.
* Asynchronous Communication: Implemented using the @Async annotation. When a client is deleted on port 8001, a background event is triggered to cascade delete the associated accounts on port 8000 without blocking the main thread.
* Containers: Project dockerized and orchestrated using docker-compose.

## How to Run the Project

Docker and Docker Compose must be installed.

1. Clone this repository.
2. Open a terminal in the root folder (where the docker-compose.yml file is located).
3. Run the following command to build and start the containers in the background:
   docker-compose up --build -d
4. The services will be available at http://localhost:8001 (Client) and http://localhost:8000 (Account).

## API Testing

The collection_bank_postman.json file is included in the project root.
1. Import this file into Postman.
2. It contains separate collections per microservice with HTTP methods (POST, GET, PUT, PATCH, DELETE) and JSON bodies ready to test the entire business flow, including balance validations and the date-filtered report.