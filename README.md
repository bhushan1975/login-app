# Login API (Java 21, Spring Boot, DynamoDB)

| Method | Path | Body / header | Result |
|---|---|---|---|
| POST | /api/auth/register | {"username","password"} | 201, 409 if taken |
| POST | /api/auth/login | {"username","password"} | 200 with JWT, 401 |
| GET | /api/me | Authorization: Bearer TOKEN | 200, 401 |

## Run locally (no AWS account needed)

    export JWT_SECRET=$(openssl rand -hex 32)
    docker compose up --build

## Try it

    curl -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' \
      -d '{"username":"deva","password":"Secret@123"}'
    curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
      -d '{"username":"deva","password":"Secret@123"}'
    curl localhost:8080/api/me -H "Authorization: Bearer <token>"

## Run against real DynamoDB

    aws cloudformation deploy --template-file infra/dynamodb.yaml \
      --stack-name login-api --capabilities CAPABILITY_IAM --region ap-south-1
    export AWS_REGION=ap-south-1 JWT_SECRET=$(openssl rand -hex 32)
    mvn spring-boot:run

Attach the stack's PolicyArn to the role that runs the app (ECS task role, EKS IRSA, EC2 role).

## Tests

    mvn test

## Before production
- Keep JWT_SECRET in AWS Secrets Manager, shared by all instances.
- Serve over HTTPS only.
- Add rate limiting on login and register (API Gateway or WAF).
- Add refresh tokens / logout if sessions must be revocable.
