package streaming.tests;

import streaming.client.YouTubeApi;
import io.restassured.response.Response;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import streaming.base.RestBase;
import static org.hamcrest.Matchers.is;


import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;

public class YouTubeVideoTests extends RestBase {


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
        assertThat(resp.statusCode(), is(200));
        assertThat(resp.path("items.size()"), greaterThan(0));
    }
}


