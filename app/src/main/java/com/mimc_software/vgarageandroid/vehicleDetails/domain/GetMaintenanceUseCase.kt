package com.mimc_software.vgarageandroid.vehicleDetails.domain

import com.mimc_software.vgarageandroid.vehicleDetails.data.MaintenanceRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class GetMaintenanceUseCase @Inject constructor(
    private val maintenanceRepository: MaintenanceRepository
){
    suspend operator fun invoke(maintenanceId: String): GetMaintenanceResult {
        return try {
            val maintenance = maintenanceRepository.getMaintenanceBy(maintenanceId)
            GetMaintenanceResult.Success(maintenance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            GetMaintenanceResult.Error(e)
        }
    }
}
