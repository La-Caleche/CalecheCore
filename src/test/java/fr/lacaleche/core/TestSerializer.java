package fr.lacaleche.core;

import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import org.apache.commons.lang3.builder.MultilineRecursiveToStringStyle;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestSerializer {

    public static void main(String[] args) {
        TestClass testClass = new TestClass("Hello World", 42, 3.14, true);

        SerializedResult serializedResult = CoreSerializer.get().serialize(testClass);
        if (serializedResult.failed()) {
            Logger.catchThrowable("Serialization failed", serializedResult.getException());
            return;
        }
        Logger.info("Serialized: " + serializedResult.get());

        DeserializedResult<TestClass> deserializedResult = CoreSerializer.get().deserialize(serializedResult.get(), TestClass.class);
        if (deserializedResult.failed()) {
            Logger.catchThrowable("Deserialization failed", deserializedResult.getException());
            return;
        }

        Logger.info("====================================");
        deserializedResult.log();

        Logger.info("result.classC.text = '%s'", deserializedResult.get().classC.text);
    }

    @Serializer(variables = {"text", "i", "d", "b", "map", "classB", "classC"})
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

            this.classB = new ClassB(this.text + " " + this.i + " " + this.d + " " + this.b, TestEnum.TEST_3);
            this.classC = new ClassC(42, "This is a test");
        }

    }

    @Serializer(variables = {"text", "subText", "token", "testEnum", "list"})
    private static class ClassB {

        public String text;
        public String subText;
        public Token token;
        public TestEnum testEnum;

        public List<Integer> list;

        public ClassB(String text, TestEnum testEnum) {
            this.list = new ArrayList<>();
            this.text = text;
            this.subText = this.text.chars().map(c -> c == ' ' ? ' ' : '*').collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
            this.token = new Token(8, false);
            this.testEnum = testEnum;

            this.list.add(1);
            this.list.add(21);
            this.list.add(42);
        }

        public String token() {
            return token.getToken();
        }

        public String getText() {
            return text;
        }

        public String getSubText() {
            return subText;
        }

    }

    @Serializer(variables = {"i", "randomText"})
    private static class ClassC extends ClassB {

        public int i;

        public ClassC(int i, String text) {
            super(text, TestEnum.TEST_2);
            this.i = i;
        }

        public String randomText() {
            return new Token(8, false).getToken();
        }

    }

    private static enum TestEnum {

        TEST_1("Test 1"),
        TEST_2("Test 2"),
        TEST_3("Test 3");

        private final String text;

        TestEnum(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }

    }

}
