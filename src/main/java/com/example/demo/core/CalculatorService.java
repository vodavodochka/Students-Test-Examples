package com.example.demo.core;

import org.springframework.stereotype.Service;

@Service
public class CalculatorService {

    public double add(double num1, double num2) {
        return num1 + num2;
    }

    public double divide(double num1, double num2) {
        if (num2 == 0.0) throw new IllegalArgumentException("Деление на ноль невозможно");
        return num1 / num2;
    }

    public boolean isEven(int number) {
        return number % 2 == 0;
    }

    public boolean isOdd(int number) {
        return number % 2 != 0;
    }
}
