package com.catalog;

import org.json.JSONObject;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class PolynomialSolver {
    private final JSONObject jsonInput;

    public PolynomialSolver(JSONObject jsonInput) {
        this.jsonInput = jsonInput;
    }

    public BigInteger findSecret() {
        JSONObject keys = jsonInput.getJSONObject("keys");
        int k = keys.getInt("k");

        List<Root> roots = new ArrayList<>();
        for (int i = 1; i <= k; i++) {
            String key = String.valueOf(i);
            JSONObject rootData = jsonInput.getJSONObject(key);
            BigInteger x = new BigInteger(key);
            String value = rootData.getString("value");
            int base = Integer.parseInt(rootData.getString("base"));
            BigInteger y = new BigInteger(value, base);
            roots.add(new Root(x, y));
        }

        BigInteger[][] A = new BigInteger[k][k];
        BigInteger[] b = new BigInteger[k];

        for (int i = 0; i < k; i++) {
            Root root = roots.get(i);
            b[i] = root.y;
            for (int j = 0; j < k; j++) {
                A[i][j] = root.x.pow(j);
            }
        }

        BigInteger[] coefficients = solve(A, b);
        return coefficients[0];
    }

    private BigInteger[] solve(BigInteger[][] A, BigInteger[] b) {
        int n = A.length;
        BigInteger[][] augmentedMatrix = new BigInteger[n][n + 1];

        for (int i = 0; i < n; i++) {
            System.arraycopy(A[i], 0, augmentedMatrix[i], 0, n);
            augmentedMatrix[i][n] = b[i];
        }

        // Gaussian elimination
        for (int i = 0; i < n; i++) {
            // Find pivot
            int max = i;
            for (int j = i + 1; j < n; j++) {
                if (augmentedMatrix[j][i].abs().compareTo(augmentedMatrix[max][i].abs()) > 0) {
                    max = j;
                }
            }

            // Swap rows
            BigInteger[] temp = augmentedMatrix[i];
            augmentedMatrix[i] = augmentedMatrix[max];
            augmentedMatrix[max] = temp;

            // Make diagonal element 1 and eliminate others
            BigInteger pivot = augmentedMatrix[i][i];
            if (pivot.equals(BigInteger.ZERO)) {
                throw new IllegalStateException("Matrix is singular or nearly singular.");
            }
            for (int j = i; j < n + 1; j++) {
                augmentedMatrix[i][j] = augmentedMatrix[i][j].divide(pivot);
            }

            for (int j = 0; j < n; j++) {
                if (i != j) {
                    BigInteger factor = augmentedMatrix[j][i];
                    for (int l = i; l < n + 1; l++) {
                        augmentedMatrix[j][l] = augmentedMatrix[j][l].subtract(factor.multiply(augmentedMatrix[i][l]));
                    }
                }
            }
        }

        BigInteger[] result = new BigInteger[n];
        for (int i = 0; i < n; i++) {
            result[i] = augmentedMatrix[i][n];
        }
        return result;
    }
}