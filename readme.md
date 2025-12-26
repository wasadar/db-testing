# DB tests

MySQL database test wrote on Java.

## Table of Contents
1. [Summary](#summary)
2. [Requirements](#requirements)
4. [Usage](#usage)

## Summary
This repository contains automated tests for MySQL database on Java.

## Requirements
- MySQL
- Java

Please install them before running app.

## Installation
1. Clone this repository to your local machine.
    ```
    git clone https://github.com/wasadar/db-testing.git
    ```
2. Execute all SQL files in this repository in ```classicmodels``` schema starting from ```mysqlsampledatabase.sql``` file.
3. Change "user" and "password" in BaseTest.java to your actual database user and password.
    
## Usage
### Running Tests
To run the automated tests using TestNG, you can use:
    ```
    mvn test
    ```
Or just run test from your IDE if it has such functionality or plugins enabling it.