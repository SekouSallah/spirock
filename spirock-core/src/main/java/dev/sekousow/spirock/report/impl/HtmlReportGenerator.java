package dev.sekousow.spirock.report.impl;

import dev.sekousow.spirockcommons.exception.SpiRockException;
import dev.sekousow.spirockcommons.model.TestResult;
import dev.sekousow.spirock.report.ReportGenerator;
import io.quarkus.qute.Engine;
import io.quarkus.qute.Template;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;

/**
 * Generates an HTML report using Qute templates and Chart.js.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class HtmlReportGenerator implements ReportGenerator {

    @Inject
    Engine engine;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
            .withZone(ZoneId.systemDefault());

    @Override
    public Path generate(TestResult result) {
        var reportDir = Paths.get(result.testRequest().reportDir());
        try {
            if (!Files.exists(reportDir)) {
                Files.createDirectories(reportDir);
            }
        } catch (IOException e) {
            throw new SpiRockException("Could not create report directory: " + reportDir, e);
        }

        var timestamp = FORMATTER.format(result.startTime());
        var fileName = result.testRequest().reportName() + "-" + timestamp + ".html";
        var reportFile = reportDir.resolve(fileName);

        try {
            Template template = engine.getTemplate("report");
            if (template == null) {
                throw new SpiRockException("Could not find report.html template in resources/templates");
            }

            var html = template.data("result", result)
                    .data("global", result.globalMetrics())
                    .data("endpoints", result.endpointMetrics())
                    .render();

            Files.writeString(reportFile, html);
            return reportFile;
        } catch (IOException e) {
            throw new SpiRockException("Failed to write HTML report to file: " + reportFile, e);
        }
    }
}
