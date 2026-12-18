# StudyLoop

## About the Project

StudyLoop is a Java based quiz application developed as part of my
Advanced Programming module. The main idea behind this project is
to help students identify their weak subjects and practise their
mistakes instead of repeating the whole quiz.

## How It Works

The quiz consists of 10 questions from five different subjects:

- Mathematics
- Physics
- Java
- Object-Oriented Programming
- Python

Each subject contains two questions. After completing the quiz,
the application displays the student's score and identifies the
subjects with the most incorrect answers.

Students can practise their incorrect answers until all mistakes
are corrected. The original score remains unchanged.

## Features

- Multiple-choice and true/false questions
- Automatic score calculation
- Weakest subject detection
- Personalised mistake practice
- Saving results in a text file
- Console and graphical user interfaces

## Object-Oriented Programming Concepts

- Encapsulation: Private variables and getter methods are used
  to protect the data.

- Inheritance: MultipleChoiceQuestion and TrueFalseQuestion
  inherit from the Question class.

- Abstraction: Question is an abstract class that defines
  common properties and methods.

- Polymorphism: Both subclasses override the checkAnswer()
  method to check answers differently.

## Project Structure

- Main.java - Runs the console version.
- Question.java - Abstract parent class for questions.
- MultipleChoiceQuestion.java - Handles multiple-choice questions.
- TrueFalseQuestion.java - Handles true/false questions.
- Quiz.java - Handles quiz logic, scoring and mistake practice.
- StudyLoopWindow.java - Graphical user interface.
- questions.txt - Stores quiz questions.
- results.txt - Automatically generated when results are saved.

## Technologies Used

- Java 21
- Java Swing
- IntelliJ IDEA
- Visual Studio Code
- Git and GitHub

## How to Run

Make sure JDK 21 is installed.

1. Download or clone the repository.
2. Open the project folder in IntelliJ IDEA.
3. Make sure questions.txt is in the project root folder.
   To run in IntelliJ IDEA
5. Open Main.java and click the green Run ▶ button for the console version.
6. Alternatively, open StudyLoopWindow.java and click the green Run ▶ button for the graphical version.

To run the application using the terminal:

Compile all Java files:

    javac *.java

Run the console version:

    java Main

Run the graphical version:

    java StudyLoopWindow

## Author

Armaan Gyawali

BEng Software Engineering

GISMA University of Applied Sciences

Module: B202 Advanced Programming
