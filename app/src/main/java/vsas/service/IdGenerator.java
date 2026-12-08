package vsas.service;

import java.util.Random;
import java.util.function.Predicate;

public class IdGenerator {
   private static final String CHARS = "0123456789";
    private final Random random;

    public IdGenerator() {
        this(new Random());
    }

    public IdGenerator(Random random) {
        this.random = random;
    }

    public String generate(String prefix, int length, Predicate<String> exists) {
        String id;
        do {
            StringBuilder sb = new StringBuilder(prefix);
            for (int i = 0; i < length; i++) {
                sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
            }
            id = sb.toString();
        } while (exists.test(id));
        return id;
    }
}