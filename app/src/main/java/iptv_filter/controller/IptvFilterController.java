package iptv_filter.controller;

import iptv_filter.dto.FilterConfigDto;
import iptv_filter.dto.FilterReportDto;
import iptv_filter.model.ChannelFilterService;
import iptv_filter.model.FilterProgressListener;
import iptv_filter.view.FilterView;
import java.io.IOException;
import java.util.Objects;

/**
 * MVC Controller connecting the {@link ChannelFilterService} model with the {@link FilterView}.
 */
public final class IptvFilterController {

    private final ChannelFilterService filterService;
    private final FilterView view;

    public IptvFilterController(ChannelFilterService filterService, FilterView view) {
        this.filterService = Objects.requireNonNull(filterService, "filterService must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
        this.filterService.addProgressListener(createProgressObserver());
    }

    public int execute(FilterConfigDto config) {
        Objects.requireNonNull(config, "config must not be null");
        view.showStart(config.csvSource(), config.outputPath().toString());
        try {
            FilterReportDto report = filterService.filterAndExport(
                    config.outputPath(),
                    config.availableChannelsOutputPath()
            );
            view.showReport(report);
            return 0;
        } catch (IOException ex) {
            view.showError("No se pudo generar la lista M3U.", ex);
            return 1;
        }
    }

    private FilterProgressListener createProgressObserver() {
        return new FilterProgressListener() {
            @Override
            public void onPlaylistLoading(String source) {
                view.showPlaylistLoading(source);
            }

            @Override
            public void onPlaylistWarning(String source, String message) {
                view.showWarning("Fuente " + source + ": " + message);
            }

            @Override
            public void onChannelMatched(String channelName, String streamUrl) {
                view.showChannelMatched(channelName, streamUrl);
            }

            @Override
            public void onChannelNotFound(String channelName) {
                view.showChannelNotFound(channelName);
            }
        };
    }
}
