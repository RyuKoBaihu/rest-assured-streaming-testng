package streaming.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import streaming.client.YouTubeApi;
import io.restassured.response.Response;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import streaming.base.RestBase;

import java.util.List;
import java.util.Map;


import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class YouTubeVideoTests extends RestBase {

    private static final Logger logger = LogManager.getLogger(YouTubeVideoTests.class);

    private YouTubeApi api;
    private String videoId;

    @BeforeMethod
    public void init() {
        this.api = new YouTubeApi(getApiKey());
        this.videoId = getSampleVideoId();
    }

    @Test(priority = 1, description = "200 OK and items[0] present")
    public void shouldReturnVideo() {
        Response resp = api.getVideos("status,contentDetails,snippet", videoId);
        List<Map<String, Object>> items = resp.jsonPath().getList("items");
        assertThat(items != null && !items.isEmpty(), is(true));
        assertThat(items.get(0).get("id") != null, is(true));
        logger.info(resp.statusCode());
    }

    @Test(priority = 2, description = "viewCount > 1")
    public void shouldReturnVideoViewCount() {
        Response resp = api.getStatistics(videoId);
        String viewCount = resp.path("items[0].statistics.viewCount");
        long views = Long.parseLong(viewCount);
        assertThat(views, greaterThan(1L));
        logger.info(resp.statusCode());
    }

    @Test(priority = 3, description = "Validate statistics: views > 1, likes > 0, comments >= 0")
    public void shouldValidateVideoStatistics() {
        Response resp = api.getStatistics(videoId);
        Map<String, Object> stats = resp.jsonPath().getMap("items[0].statistics");
        long views = Long.parseLong((String) stats.get("viewCount"));
        long likes = Long.parseLong((String) stats.get("likeCount"));
        long comments = Long.parseLong((String) stats.get("commentCount"));
        assertThat(views, greaterThan(1L));
        assertThat(likes, greaterThan(0L));
        assertThat(comments, greaterThanOrEqualTo(0L));
        logger.info(resp.statusCode());
    }
}