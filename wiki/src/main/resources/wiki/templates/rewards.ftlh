<div id="rewards" class="rewards">
    <h1>Point Rewards</h1>
    <div class="reward-container">
        <#list content.groups as group>
        <div class="reward-group">
            <h2>
                <span class="material-symbols-outlined">rewarded_ads</span>
                ${group.cost} Points
            </h2>
            <div class="reward-cards">
                <#list group.rewards as reward>
                <div class="reward-card transition">
                    <div class="card-header">
                        <h3>${reward.reward}</h3>
                    </div>
                    <div class="card-body">
                        <#if reward.description??>
                        <div class="card-body-item">
                            <p>${reward.description}</p>
                        </div>
                        </#if>
                        <#if reward.xpGained??>
                        <div class="card-body-item">
                            <span class="material-symbols-outlined">school</span>
                            <p><strong>XP Gained:</strong> ${reward.xpGained}</p>
                        </div>
                        </#if>
                        <#assign duration = content.duration(reward)>
                        <#if duration?has_content>
                        <div class="card-body-item">
                            <span class="material-symbols-outlined">schedule</span>
                            <p><strong>Duration:</strong> ${duration}*</p>
                        </div>
                        </#if>
                    </div>
                </div>
                </#list>
            </div>
        </div>
        </#list>
    </div>
    <p class="disclamer">
        *Duration is in game time, which roughly maps to real time including time between sessions.
        When creating a new character a willing character's points can be used to buy rewards for them.
        Characters created this way do not need to wait if the reward specifies a duration.
        This is a way to help new characters get a head start and to encourage cooperation.
    </p>
</div>
