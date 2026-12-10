package iptv_filter.view;

import iptv_filter.dto.FilterReportDto;
import java.io.PrintStream;
import java.util.Objects;

/**
 * Console-based MVC View implementation.
 */
public final class ConsoleFilterView implements FilterView {

    private final PrintStream out;
    private final PrintStream err;

    public ConsoleFilterView() {
        this(System.out, System.err);
    }

    public ConsoleFilterView(PrintStream out, PrintStream err) {
        this.out = Objects.requireNonNull(out);
        this.err = Objects.requireNonNull(err);
    }

    @Override
    public void showStart(String csvSource, String outputPath) {
        out.println("=== IPTV Filter ===");
        out.println("CSV de canales : " + csvSource);
        out.println("Archivo salida : " + outputPath);
        out.println();
    }

    @Override
    public void showPlaylistLoading(String source) {
        out.println("[FUENTE] Descargando lista M3U: " + source);
    }

    @Override
    public void showWarning(String message) {
        out.println("[AVISO] " + message);
    }

    @Override
    public void showChannelMatched(String channelName, String streamUrl) {
        out.println("  [OK] " + channelName + " -> " + streamUrl);
    }

    @Override
    public void showChannelNotFound(String channelName) {
        out.println("  [--] No encontrado: " + channelName);
    }

    @Override
    public void showReport(FilterReportDto report) {
        out.println();
        out.println("=== Resumen de Ejecución ===");
        out.println("Canales solicitados    : " + report.totalRequested());
        out.println("Canales incluidos      : " + report.totalMatched());
        out.println("Canales sin enlace     : " + report.unmatchedChannelNames().size());
        out.println("Canales disponibles    : " + report.totalAvailableInPlaylists());
        out.println("Lista M3U generada     : " + report.outputPath().toAbsolutePath());
        out.println("CSV canales disponibles: " + report.availableChannelsCsvPath().toAbsolutePath());
        if (!report.warnings().isEmpty()) {
            out.println("Advertencias           : " + report.warnings().size());
        }
    }

    @Override
    public void showError(String message, Throwable cause) {
        err.println("[ERROR] " + message);
        if (cause != null && cause.getMessage() != null) {
            err.println("Detalle: " + cause.getMessage());
        }
    }
}
