# Calculator App – Spring Boot + Angular

A full stack calculator I built with Spring Boot on the backend and Angular on the frontend. Angular only takes care of the screen and the buttons. The actual calculation happens on the server through a REST API.

I built it to practise the setup I use at work: an Angular frontend talking to a Spring Boot backend, with proper validation and error handling between the two.

## Features

- Addition, subtraction, multiplication, division, brackets, powers, square root and percent
- Uses BigDecimal, so decimal answers come out exact (0.1 + 0.2 gives 0.3, not 0.30000000000000004)
- Clear error messages for cases like dividing by zero, a missing bracket or an invalid number
- History panel that keeps the last 20 calculations. Click any entry to use it again
- Works from the keyboard too: numbers, operators, Enter for equals, Backspace and Esc

## Tech Stack

| Layer    | Technology                     |
|----------|--------------------------------|
| Backend  | Java 8, Spring Boot 2.7, Maven |
| Frontend | Angular 15, TypeScript         |
| API      | REST (JSON)                    |

## How it works

When you press equals, Angular sends the expression to `POST /api/calculator/evaluate`. On the backend I wrote a small recursive descent parser instead of using a script engine or `eval`. It reads the expression character by character, follows the normal order of operations, and rejects anything that isn't valid maths. All exceptions go through one global handler, so the frontend always gets a clean JSON error message back.

## API

| Method | Endpoint                 | Description             |
|--------|--------------------------|-------------------------|
| POST   | /api/calculator/evaluate | Calculate an expression |
| GET    | /api/calculator/history  | Get recent calculations |
| DELETE | /api/calculator/history  | Clear history           |

## Running locally

**Backend**

```
mvn spring-boot:run
```

Runs on http://localhost:8080

**Frontend**

```
cd Frontend
npm install
npm start
```

Then open the address shown in the terminal, usually http://localhost:4200.

## What I'd add next

- Save history to a database (H2 or Oracle)
- Unit tests for the Angular component
- A Docker setup so both parts start with one command