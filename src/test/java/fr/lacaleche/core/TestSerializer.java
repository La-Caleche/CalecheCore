package fr.lacaleche.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.serializer.annotations.Serializer;
import fr.lacaleche.core.utils.serializer.interfaces.CoreSerializer;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class TestSerializer {

    public static void main(String[] args) {
        TestClass testClass = new TestClass("Hello World", 42, 3.14, true);

        String serialized = CoreSerializer.get().serialize(testClass).get();

        TestClass deserialized = CoreSerializer.get().deserialize(serialized, TestClass.class);

        Logger.info("Serialized: " + serialized);
        Logger.info("====================================");
        Logger.info("Deserialized: " + deserialized);
        Logger.info("text : " + deserialized.text);
        Logger.info("i : " + deserialized.i);
        Logger.info("d : " + deserialized.d);
        Logger.info("b : " + deserialized.b);
        Logger.info("classB.text : " + deserialized.classB.text);
        Logger.info("classB.subText : " + deserialized.classB.subText);
        Logger.info("classC.text : " + deserialized.classC.text);
        Logger.info("map : " + deserialized.map);
        Logger.info("map.get(\"i\") : " + deserialized.map.get("i"));
        Logger.info("map.get(\"i*2\") : " + deserialized.map.get("i*2"));
        Logger.info("map.get(\"i*5\") : " + deserialized.map.get("i*5"));
        Logger.info("type of map.get(\"i\") : " + deserialized.map.get("i").getClass().getName());
        Logger.info("type of map.get(\"i*2\") : " + deserialized.map.get("i*2").getClass().getName());
        Logger.info("type of map.get(\"i*5\") : " + deserialized.map.get("i*5").getClass().getName());
    }

    @Serializer(variables = {"text", "i", "d", "b", "map", "classB", "classC.text"})
    private static class TestClass {

        private String text;
        private int i;
        private double d;
        private boolean b;

        private Map<String, Integer> map;

        private ClassB classB;
        private ClassC classC;

        public TestClass(String text, int i, double d, boolean b) {
            this.text = text;
            this.i = i;
            this.d = d;
            this.b = b;

            this.map = new HashMap<>();
            this.map.put("i", this.i);
            this.map.put("i*2", this.i * 2);
            this.map.put("i*5", this.i * 5);

            this.classB = new ClassB(this.text + " " + this.i + " " + this.d + " " + this.b);
            this.classC = new ClassC("This is a test");
        }

    }

    @Serializer(variables = {"text", "subText"})
    private static class ClassB {

        private String text;
        private String subText;

        public ClassB(String text) {
            this.text = text;
            this.subText = this.text.chars().map(c -> c == ' ' ? ' ' : '*').collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
        }

    }

    private static class ClassC {


        private String text;

        public ClassC(String text) {
            this.text = text;
        }

    }

}
