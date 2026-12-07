package com.fleetcontrol.app.domain.model

data class TruckCatalog(
    val readyTemplates: List<Truck>,
    val ownTemplates: List<TruckTemplate>,
    val frequentlyUsed: List<Truck>,
)
