package vallterra.bookkeeper.backend.reward.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.PointReward;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.reward.PointRewardRepository;

import java.util.List;

import static org.jooq.generated.Tables.POINT_REWARD;

@Repository
@RequiredArgsConstructor
public class PointRewardRepositoryImpl implements PointRewardRepository {

    private final DSLContext db;

    @Override
    public List<PointReward> findAllByCost() {
        return db.selectFrom(POINT_REWARD)
                .orderBy(POINT_REWARD.POINT_COST, POINT_REWARD.ID)
                .fetchInto(PointReward.class);
    }

}
