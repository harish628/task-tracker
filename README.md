# Task Tracker — End-to-End DevOps Practice Project

Deliberately boring CRUD API. The app is not the point — the pipeline is.

## Stack
Spring Boot 3.3 (Java 21) · Maven · MySQL · SNS notifications · Actuator/Prometheus metrics

## 1. Run it locally first (sanity check before anything else)

Requires: Java 21, Maven, and a local MySQL (or just use Docker for MySQL only).

```bash
# quick local MySQL for dev
docker run -d --name tasktracker-mysql \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=tasktracker \
  -p 3306:3306 mysql:8

mvn clean test          # run unit/integration tests (uses H2, no DB needed)
mvn spring-boot:run     # starts on :8080, connects to the MySQL above
```

Test it:
```bash
curl -X POST localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Set up Terraform VPC","description":"public+private subnets"}'

curl localhost:8080/api/tasks
curl localhost:8080/actuator/health
curl localhost:8080/actuator/prometheus
```

## 2. Code quality gates

```bash
# SonarQube - run a local server first: docker run -d -p 9000:9000 sonarqube:lts-community
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=task-tracker \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=<your-token>

# OWASP dependency check
mvn org.owasp:dependency-check-maven:check
# report lands at target/dependency-check-report.html
```

## 3. Containerize + scan

```bash
docker build -t harishgundimeda/task-tracker:1.0.0 .

# Trivy scan before you ever push it anywhere
trivy image harishgundimeda/task-tracker:1.0.0

# push to ECR (after `aws ecr get-login-password | docker login ...`)
docker tag harishgundimeda/task-tracker:1.0.0 <account-id>.dkr.ecr.ap-south-1.amazonaws.com/task-tracker:1.0.0
docker push <account-id>.dkr.ecr.ap-south-1.amazonaws.com/task-tracker:1.0.0
```

## 4. Environment variables (for RDS / SNS in AWS)

| Var | Purpose | Default |
|---|---|---|
| `DB_HOST` | RDS endpoint | localhost |
| `DB_PORT` | | 3306 |
| `DB_NAME` | | tasktracker |
| `DB_USER` | | root |
| `DB_PASSWORD` | | root |
| `SNS_ENABLED` | turn on real SNS publishing | false |
| `SNS_TOPIC_ARN` | | (empty) |
| `AWS_REGION` | | ap-south-1 |
| `SERVER_PORT` | | 8080 |

With `SNS_ENABLED=false` (default), completed tasks just log instead of
publishing — so the app runs fine with zero AWS setup while you're still
on the local/Docker phase.

## Roadmap (today)
1. ✅ App scaffolded (this repo)
2. Push to GitHub, set up backlog
3. Tests + Sonar + OWASP scan
4. Dockerize + Trivy scan + push to ECR
5. Terraform: VPC, IAM, RDS, SNS, ASG+ELB
6. Deploy, verify live against RDS
7. (Day 2) Jenkins/CodePipeline, Ansible, Docker Swarm → EKS, Prometheus/Grafana/CloudWatch/New Relic
