package vallterra.wiki.reward.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.generated.tables.pojos.PointReward;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vallterra.bookkeeper.backend.reward.PointRewardRepository;
import vallterra.wiki.reward.PointRewardService;
import vallterra.wiki.reward.RewardsContent;

import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PointRewardServiceImpl implements PointRewardService {

    private final PointRewardRepository pointRewardRepository;

    @Override
    @Transactional(readOnly = true)
    public RewardsContent rewardsByPointCost() {
        var rewards = pointRewardRepository.findAllByCost()
                .stream()
                .collect(Collectors.groupingBy(
                        PointReward::getPointCost,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        var groups = rewards.entrySet().stream()
                .map(entry -> new RewardsContent.Group(entry.getKey(), entry.getValue()))
                .toList();

        return new RewardsContent(groups);
    }

}
