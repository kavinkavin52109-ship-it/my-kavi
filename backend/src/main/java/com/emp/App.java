package com.emp;

import static spark.Spark.*;

import com.google.gson.Gson;
import java.io.*;
import java.util.*;

public class App {

    static class Value {
        String value;
    }

    private static final String FILE = "data.json";
    private static Gson gson = new Gson();

    public static void main(String[] args) {

        port(3000);

        // GET all values
        get("/data", (req, res) -> {
            res.type("application/json");
            return readData();
        }, gson::toJson);

        // POST new value
        post("/data", (req, res) -> {
            res.type("application/json");
            Value v = gson.fromJson(req.body(), Value.class);
            List<Value> list = readData();
            list.add(v);
            writeData(list);
            return Map.of("message", "Saved!");
        }, gson::toJson);
    }

    private static List<Value> readData() {
        try {
            File f = new File(FILE);
            if (!f.exists()) return new ArrayList<>();
            Reader r = new FileReader(f);
            Value[] arr = gson.fromJson(r, Value[].class);
            return arr == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(arr));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private static void writeData(List<Value> list) {
        try (Writer w = new FileWriter(FILE)) {
            gson.toJson(list, w);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
