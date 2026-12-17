package com.mimc_software.vgarageandroid.addMaintenance.domain

import com.mimc_software.vgarageandroid.vehicleDetails.data.MaintenanceRepository
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.MaintenanceModel
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.toEntity
import javax.inject.Inject

class UpdateMaintenanceUseCase @Inject constructor(
    private val maintenanceRepository: MaintenanceRepository,
) {
    suspend operator fun invoke(maintenance: MaintenanceModel): Boolean {
        return maintenanceRepository.update(maintenance.toEntity()) == 1
    }
}
