package com.example.domain

enum class PlanType(val displayName: String, val price: String, val badgeColorHex: Long) {
    FREE("FREE", "Grátis", 0xFF757575),
    PRO("PRO", "€4.99/mês ou €39.99/ano", 0xFFFC5200), // Strava orange
    ELITE("ELITE", "€79.99/ano Premium", 0xFFFFD700) // Gold
}

enum class Feature(val displayName: String, val description: String) {
    CLOUD_SYNC("Histórico Ilimitado na Nuvem", "Sincronize todas as suas atividades com servidores seguros."),
    SOCIAL_POST("Criar Postagens", "Publique as suas atividades, fotos e conquistas no feed social."),
    SOCIAL_COMMENT("Comentar em Atividades", "Participe de conversas e comente no feed dos seus amigos."),
    SOCIAL_LIKE("Curtir Atividades", "Dê kudos e curta as atividades dos seus amigos."),
    SEGMENTS("Segmentos Automáticos", "Descubra e dispute trechos criados por outros atletas."),
    LEADERBOARDS("Classificações Completas", "Veja classificações por gênero, ano, faixa etária e supere recordes."),
    ADVANCED_ANALYTICS("Análises Avançadas", "Gráficos detalhados, parciais por km e zonas de frequência cardíaca."),
    EXPORT_GPX("Exportar GPX/TCX/FIT", "Baixe os arquivos de rota e exporte para outros dispositivos."),
    HEART_RATE_BLUETOOTH("Frequência Cardíaca Bluetooth", "Integração direta com wearables e cintas cardíacas."),
    CUSTOM_WORKOUTS("Treinos Personalizados", "Acesso a planos de treino completos para 5K, 10K, meia e maratona."),
    AI_COACH("Coach IA (Elite)", "Planos adaptativos de treino e recuperação gerados por Inteligência Artificial."),
    BIOMECHANICS("Análise Biomecânica", "Métricas como oscilação vertical, cadência e tempo de contacto estimado."),
    ATHLETE_COMPARISON("Comparação Avançada", "Compare sua performance com atletas do mesmo perfil físico."),
    MONTHLY_REPORTS("Relatórios Mensais PDF", "Relatórios detalhados exportáveis para acompanhar sua evolução."),
    BETA_FEATURES("Acesso Antecipado Beta", "Experimente novas funcionalidades exclusivas antes de todo mundo."),
    NO_ADS("Sem Anúncios", "Experiência de uso totalmente livre de anúncios e banners publicitários.")
}

object FeatureGate {
    fun isAvailable(feature: Feature, plan: PlanType): Boolean {
        val required = getRequiredPlan(feature)
        return plan.ordinal >= required.ordinal
    }

    fun getRequiredPlan(feature: Feature): PlanType {
        return when (feature) {
            Feature.CLOUD_SYNC -> PlanType.PRO
            Feature.SOCIAL_POST -> PlanType.PRO
            Feature.SOCIAL_COMMENT -> PlanType.PRO
            Feature.SOCIAL_LIKE -> PlanType.PRO
            Feature.SEGMENTS -> PlanType.PRO
            Feature.LEADERBOARDS -> PlanType.PRO
            Feature.ADVANCED_ANALYTICS -> PlanType.PRO
            Feature.EXPORT_GPX -> PlanType.PRO
            Feature.HEART_RATE_BLUETOOTH -> PlanType.PRO
            Feature.CUSTOM_WORKOUTS -> PlanType.PRO
            Feature.NO_ADS -> PlanType.PRO
            
            Feature.AI_COACH -> PlanType.ELITE
            Feature.BIOMECHANICS -> PlanType.ELITE
            Feature.ATHLETE_COMPARISON -> PlanType.ELITE
            Feature.MONTHLY_REPORTS -> PlanType.ELITE
            Feature.BETA_FEATURES -> PlanType.ELITE
        }
    }
}
