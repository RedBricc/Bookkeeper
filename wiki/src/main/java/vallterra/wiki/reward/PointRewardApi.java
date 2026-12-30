package vallterra.wiki.reward;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.page.WikiViewType;
import vallterra.wiki.security.WikiSession;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

@Controller
@RequiredArgsConstructor
public class PointRewardApi {

    private final WikiPages wikiPages;
    private final WikiSession wikiSession;
    private final PointRewardService pointRewardService;

    @RequestMapping(path = "/rewards", method = {GET, POST})
    public ModelAndView rewards() {
        return wikiPages.page(
                WikiViewType.REWARDS,
                wikiSession.viewer(),
                pointRewardService.rewardsByPointCost()
        );
    }

}
