package vallterra.wiki.reward;

import org.jooq.generated.tables.pojos.PointReward;
import vallterra.bookkeeper.backend.util.BookkeeperDateTimeUtils;
import vallterra.wiki.page.WikiContent;

import java.util.List;

public record RewardsContent(
        List<Group> groups
) implements WikiContent {

    public record Group(Integer cost,
                        List<PointReward> rewards) {
    }

    @SuppressWarnings("unused") // Called from rewards.ftlh
    public String duration(PointReward reward) {
        return BookkeeperDateTimeUtils.formatRewardDuration(reward.getDuration());
    }

}
