package dev.sekousow.spirock.cli;

import picocli.CommandLine.IVersionProvider;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class SpiRockVersionProvider implements IVersionProvider {

    @Override
    public String[] getVersion() {
        return new String[]{
            "@|bold,cyan Spirock|@ @|bold 1.0.0|@",
            "Built with Quarkus 3.38 + Java 21",
            "Author: Sékou Sallah Sow <sowsekou@hotmail.com>"
        };
    }
}
