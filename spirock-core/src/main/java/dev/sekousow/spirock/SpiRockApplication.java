package dev.sekousow.spirock;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@QuarkusMain
public class SpiRockApplication {

    public static void main(String... args) {
        Quarkus.run(args);
    }
}
