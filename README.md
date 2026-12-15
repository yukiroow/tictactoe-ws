# XOxO API

This repository contains my JAX RS Java EE 8 REST API implementation for the Webservices training module.


## Getting Started

1. Clone Repository
```shell
git clone https://github.com/yukiroow/tictactoe-ws.git
```
2. Build and Package the project
```shell
mvn clean package
```

3. Deploy to Payara5
```shell
asadmin deploy target/tictactoe-ws-1.0.0.war
```
> Make sure your Payara5 instance is running `asadmin start-domain`

## Original Project Specifications

The full specification for this project is maintained in [project.md](project.md).