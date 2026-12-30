package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.types.YearToSecond;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Period;

import static org.assertj.core.api.Assertions.assertThat;
import static org.jooq.generated.Tables.POINT_REWARD;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class PointRewardApiTest extends AbstractWikiIntegrationTest {

    private final DSLContext db;
    private final MockMvc mockMvc;

    @Test
    void groupsRewardsByAscendingPointCostWithExactDurationsAndOptionalFields() throws Exception {
        db.insertInto(POINT_REWARD)
                .columns(
                        POINT_REWARD.POINT_COST,
                        POINT_REWARD.REWARD,
                        POINT_REWARD.DURATION,
                        POINT_REWARD.XP_GAINED
                )
                .values(
                        40,
                        "Supplies",
                        YearToSecond.valueOf(Period.ofMonths(2)),
                        null
                )
                .values(
                        20,
                        "Training",
                        YearToSecond.valueOf(Duration.ofDays(7)),
                        5
                )
                .values(
                        20,
                        "Travel",
                        YearToSecond.valueOf(Duration.ofMinutes(90)),
                        null
                )
                .values(
                        20,
                        "Rest",
                        null,
                        0
                )
                .execute();

        var page = mockMvc.perform(get("/rewards")).andExpect(status().isOk()).andReturn();
        var groups = Jsoup.parse(page.getResponse().getContentAsString()).select(".reward-group");
        assertThat(groups.eachText()).containsSubsequence(
                groups.select(".reward-group:contains(Training)").text(),
                groups.select(".reward-group:contains(Supplies)").text()
        );
        var cheap = groups.select(".reward-group:contains(Training)");
        assertThat(cheap.text()).contains(
                "20 Points",
                "1 week",
                "90 minutes",
                "XP Gained: 0",
                "XP Gained: 5"
        );
        assertThat(cheap.select(".reward-card:contains(Rest)").text()).doesNotContain("Duration:");
        assertThat(groups.select(".reward-group:contains(Supplies)").text()).contains("40 Points", "2 months");
    }

}
