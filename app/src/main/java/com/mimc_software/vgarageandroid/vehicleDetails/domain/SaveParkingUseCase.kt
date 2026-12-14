package com.mimc_software.vgarageandroid.vehicleDetails.domain

import com.mimc_software.vgarageandroid.vehicleDetails.data.ParkingRepository
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.ParkingFormModel
import com.mimc_software.vgarageandroid.vehicleDetails.ui.model.toEntity
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class SaveParkingUseCase @Inject constructor(
    private val parkingRepository: ParkingRepository
) {
    suspend operator fun invoke(parkingModel: ParkingFormModel, isNew: Boolean): SaveParkingResult {
        return try {
            if (isNew) {
                parkingRepository.add(parkingModel.toEntity())
            } else {
                check(parkingRepository.updateParking(parkingModel) == 1) {
                    "No se encontró el aparcamiento que se quería actualizar."
                }
            }
            SaveParkingResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SaveParkingResult.Error(e)
        }
    }
}
