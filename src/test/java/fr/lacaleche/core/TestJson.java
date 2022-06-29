package fr.lacaleche.core;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TestJson {

    public static void main(String[] args) {
        List<String> test = new ArrayList<>();
        test.add("a");
        test.add("b");
        test.add("c");

        JSONObject json = new JSONObject();
        JSONArray array = new JSONArray();
        for (String s : test) {
            array.put(s);
        }
        json.put("test", array);
        System.out.println(json);
    }

}
