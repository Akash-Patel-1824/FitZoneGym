FitZone Gym Management System

Project Overview

FitZone is a full-stack Gym Management Website developed using Java Spring Boot and MySQL. It helps gym administrators manage members, trainers, membership plans, attendance, and fitness activities.

Technologies Used

Frontend

- HTML
- CSS
- JavaScript
- Bootstrap

Backend

- Java 21
- Spring Boot
- REST API
- Maven

Database

- MySQL
- Amazon RDS

AWS & DevOps

- AWS EC2
- Application Load Balancer (ALB)
- Amazon RDS
- Amazon ECR
- Amazon CloudWatch
- IAM
- GitHub
- Jenkins
- Docker
- Terraform

Key Features

- Admin, Trainer, and Client login/logout
- Separate dashboards for each role
- Member management
- Trainer management
- Membership plans and fee management
- Attendance tracking
- Trainer assignment
- Workout and fitness progress management
- Membership renewal management

AWS 3-Tier Architecture

1. Web Tier: Application Load Balancer
2. Application Tier: Amazon EC2 running the Spring Boot application
3. Database Tier: Amazon RDS MySQL

CI/CD Pipeline

VS Code → GitHub → Jenkins → Maven Build → Docker Image → Amazon ECR → EC2 Deployment → Application Load Balancer

Monitoring

Amazon CloudWatch is used for EC2 monitoring, CPU utilization metrics, alarms, and application infrastructure monitoring.

Project Screenshots

Screenshots of the application, AWS infrastructure, Jenkins pipeline, and CloudWatch monitoring are available in the "Screenshots" folder.

How to Run Locally

1. Clone the repository:
   "git clone https://github.com/Akash-Patel-1824/FitZoneGym.git"

2. Open the project in VS Code or IntelliJ IDEA.

3. Configure your MySQL database connection.

4. Build the application:
   "mvn clean package"

5. Run the application:
   "mvn spring-boot:run"

6. Open:
   "http://localhost:8080"

Author

Akash Patel
