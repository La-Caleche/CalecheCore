package fr.lacaleche.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.serializer.annotations.Serializer;
import fr.lacaleche.core.utils.serializer.interfaces.CoreSerializer;

import java.util.Random;

public class TestSerializer {

    public static void main(String[] args) {
        TestClass testClass = new TestClass("Hello World", 42, 3.14, true);

        System.out.println(CoreSerializer.get().serialize(testClass).get());
    }

    @Serializer(variables = {"text", "i", "d", "b", "classB"})
    private static class TestClass {

        private String text;
        private int i;
        private double d;
        private boolean b;

        private ClassB classB;

        public TestClass(String text, int i, double d, boolean b) {
            this.text = text;
            this.i = i;
            this.d = d;
            this.b = b;

            this.classB = new ClassB(this.text + " " + this.i + " " + this.d + " " + this.b);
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

}
