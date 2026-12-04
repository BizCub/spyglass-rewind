multiloader {
    setMREnvironment(mrEnvs.clientOnly)
    setCFEnvironment(cfEnvs.client)

    configureLoaders {
        addDependency(
            dependency = getSimpleConfigLibDep("3.0"),
            isPublishDepEnabled = true
        )

        if (isFabric) {
            addDependency(
                dependency = "net.fabricmc.fabric-api:fabric-api:${getDep("fabric-api")}",
                isPublishDepEnabled = true,
                isPublishDepRequired = true
            )
            addDependency(
                repository = "maven.terraformersmc.com/releases",
                dependency = "com.terraformersmc:modmenu:${getDep("modmenu")}",
                isPublishDepEnabled = true
            )
        }
    }
}
