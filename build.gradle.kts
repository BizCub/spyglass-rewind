multiloader {
    setMREnvironment(mrEnvs.clientOnly)
    setCFEnvironment(cfEnvs.client)

    configureLoaders {
        addDependency(
            dependency = getSimpleConfigLibDep(),
            isPublishDepEnabled = true
        )

        if (isFabric) {
            addDependency(dependency = "net.fabricmc:fabric-loader:${getDep("fabric")}")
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
