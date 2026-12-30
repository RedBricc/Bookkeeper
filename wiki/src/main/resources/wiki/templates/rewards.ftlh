{{ block "rewards" . }}
<div id="rewards" class="rewards">
    <h1>Point Rewards</h2>
    <div class="reward-container">
        {{ range $pointCost, $rewards := .RewardsByPointCost }}
        <div class="reward-group">
            <h2>
                <span class="material-symbols-outlined">rewarded_ads</span>
                {{ $pointCost }} Points
            </h2>
            <div class="reward-cards">
                {{ range $rewards }}
                <div class="reward-card transition">
                    <div class="card-header">
                        <h3>{{ .Reward }}</h3>
                    </div>
                    <div class="card-body">
                        {{ if .Description.Valid }}
                        <div class="card-body-item">
                            <p>{{ .Description.String }}</p>
                        </div>
                        {{ end }}
                        {{ if .XpGained.Valid }}
                        <div class="card-body-item">
                            <span class="material-symbols-outlined">school</span>
                            <p><strong>XP Gained:</strong> {{ .XpGained.Int64 }}</p>
                        </div>
                        {{ end }}
                        {{ if .Duration.String }}
                        <div class="card-body-item">
                            <span class="material-symbols-outlined">schedule</span>
                            <p><strong>Duration:</strong> {{ .Duration }}*</p>
                        </div>
                        {{ end }}
                    </div>
                </div>
                {{ end }}
            </div>
        </div>
        {{ end }}
    </div>
    <p class="disclamer">
        *Duration is in game time, which roughly maps to real time including time between sessions.
        When creating a new character a willing character's points can be used to buy rewards for them.
        Characters created this way do not need to wait if the reward specifies a duration.
        This is a way to help new characters get a head start and to encourage cooperation.
    </p>
</div>
{{ end }}