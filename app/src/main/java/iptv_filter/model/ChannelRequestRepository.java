package iptv_filter.model;

import iptv_filter.dto.ChannelRequestDto;
import java.io.IOException;
import java.util.List;

/**
 * Repository contract for loading desired channel requests.
 */
public interface ChannelRequestRepository {
    List<ChannelRequestDto> loadAll() throws IOException;
}
