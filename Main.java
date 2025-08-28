package com.catalog;

import org.json.JSONObject;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        String jsonFilePath = "src/main/resources/testcase.json";
        try {
            String content = new String(Files.readAllBytes(Paths.get(jsonFilePath)));
            JSONObject jsonObject = new JSONObject(content);
            PolynomialSolver solver = new PolynomialSolver(jsonObject);
            BigInteger secret = solver.findSecret();
            System.out.println("The secret (C) is: " + secret);
        } catch (IOException e) {
            System.err.println("Error reading the JSON file: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}