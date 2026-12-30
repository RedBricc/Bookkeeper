package vallterra.bookkeeper.backend.reward;

import org.jooq.generated.tables.pojos.PointReward;

import java.util.List;

public interface PointRewardRepository {

    List<PointReward> findAllByCost();

}
