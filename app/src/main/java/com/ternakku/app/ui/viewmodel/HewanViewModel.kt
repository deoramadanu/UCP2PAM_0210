package com.ternakku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ternakku.app.data.model.HewanDto
import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.data.repository.ApiResult
import com.ternakku.app.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val hewanList: List<HewanDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "semua",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val sessionExpiredMessage: String? = null
)

data class HewanDetailUiState(
    val hewan: HewanDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false,
    val sessionExpiredMessage: String? = null
)

data class HewanFormUiState(
    val isEditMode: Boolean = false,
    val editingId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccessMessage: String? = null,
    val sessionExpiredMessage: String? = null
)

class HewanViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    private val _listState = MutableStateFlow(HewanListUiState())
    val listState: StateFlow<HewanListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(HewanDetailUiState())
    val detailState: StateFlow<HewanDetailUiState> = _detailState.asStateFlow()

    private val _formState = MutableStateFlow(HewanFormUiState())
    val formState: StateFlow<HewanFormUiState> = _formState.asStateFlow()

    private var searchJob: Job? = null

    fun loadHewan(
        search: String = _listState.value.searchQuery,
        status: String = _listState.value.selectedStatus
    ) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            val statusParam = if (status == "semua") null else status
            when (val result = hewanRepository.getAllHewan(search = search, status = statusParam)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            hewanList = result.data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _listState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            sessionExpiredMessage = if (result.isUnauthorized) result.message else null
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadHewan(search = query, status = _listState.value.selectedStatus)
        }
    }

    fun onStatusFilterChange(status: String) {
        _listState.update { it.copy(selectedStatus = status) }
        loadHewan(search = _listState.value.searchQuery, status = status)
    }

    fun deleteHewanFromList(hewan: HewanDto) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = hewanRepository.deleteHewan(hewan.id)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(snackbarMessage = "${hewan.nama} berhasil dihapus")
                    }
                    loadHewan()
                }
                is ApiResult.Error -> {
                    _listState.update {
                        it.copy(
                            isLoading = false,
                            snackbarMessage = result.message,
                            sessionExpiredMessage = if (result.isUnauthorized) result.message else null
                        )
                    }
                }
            }
        }
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = HewanDetailUiState(isLoading = true)
            when (val result = hewanRepository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _detailState.value = HewanDetailUiState(hewan = result.data, isLoading = false)
                }
                is ApiResult.Error -> {
                    _detailState.value = HewanDetailUiState(
                        isLoading = false,
                        errorMessage = result.message,
                        sessionExpiredMessage = if (result.isUnauthorized) result.message else null
                    )
                }
            }
        }
    }

    fun deleteHewanFromDetail(id: Int) {
        viewModelScope.launch {
            _detailState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = hewanRepository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _detailState.update { it.copy(isLoading = false, isDeleted = true) }
                    _listState.update { it.copy(snackbarMessage = result.data) }
                    loadHewan()
                }
                is ApiResult.Error -> {
                    _detailState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            sessionExpiredMessage = if (result.isUnauthorized) result.message else null
                        )
                    }
                }
            }
        }
    }

    fun initForm(hewanId: Int) {
        if (hewanId <= 0) {
            _formState.value = HewanFormUiState(isEditMode = false, editingId = null)
            return
        }

        viewModelScope.launch {
            _formState.value = HewanFormUiState(isEditMode = true, editingId = hewanId, isLoading = true)
            when (val result = hewanRepository.getHewanById(hewanId)) {
                is ApiResult.Success -> {
                    val h = result.data
                    _formState.value = HewanFormUiState(
                        isEditMode = true,
                        editingId = h.id,
                        nama = h.nama,
                        jenis = h.jenis,
                        tanggalLahir = h.tanggalLahir?.take(10) ?: "",
                        harga = h.harga.toString(),
                        status = h.status,
                        isLoading = false
                    )
                }
                is ApiResult.Error -> {
                    _formState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            sessionExpiredMessage = if (result.isUnauthorized) result.message else null
                        )
                    }
                }
            }
        }
    }

    fun onFormNamaChange(value: String) = _formState.update { it.copy(nama = value, errorMessage = null) }
    fun onFormJenisChange(value: String) = _formState.update { it.copy(jenis = value, errorMessage = null) }
    fun onFormTanggalLahirChange(value: String) = _formState.update { it.copy(tanggalLahir = value, errorMessage = null) }
    fun onFormHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _formState.update { it.copy(harga = digitsOnly, errorMessage = null) }
    }
    fun onFormStatusChange(value: String) = _formState.update { it.copy(status = value, errorMessage = null) }

    fun submitForm() {
        val state = _formState.value
        val nama = state.nama.trim()
        val jenis = state.jenis.trim()
        val hargaInt = state.harga.toIntOrNull()
        val tanggal = state.tanggalLahir.trim().ifBlank { null }

        when {
            nama.isBlank() -> {
                _formState.update { it.copy(errorMessage = "Nama hewan wajib diisi") }
                return
            }
            jenis.isBlank() -> {
                _formState.update { it.copy(errorMessage = "Jenis hewan wajib diisi") }
                return
            }
            hargaInt == null || hargaInt <= 0 -> {
                _formState.update { it.copy(errorMessage = "Harga harus berupa angka lebih dari 0") }
                return
            }
            tanggal != null && !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(tanggal) -> {
                _formState.update { it.copy(errorMessage = "Format tanggal lahir harus YYYY-MM-DD") }
                return
            }
        }

        val request = HewanRequest(
            nama = nama,
            jenis = jenis,
            tanggalLahir = tanggal,
            harga = hargaInt!!,
            status = state.status
        )

        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (state.isEditMode && state.editingId != null) {
                hewanRepository.updateHewan(state.editingId, request)
            } else {
                hewanRepository.createHewan(request)
            }

            when (result) {
                is ApiResult.Success -> {
                    val msg = result.message ?: if (state.isEditMode) "Data hewan diperbarui" else "Data hewan ditambahkan"
                    _formState.update { it.copy(isSaving = false, saveSuccessMessage = msg) }
                    _listState.update { it.copy(snackbarMessage = msg) }
                    loadHewan()
                }
                is ApiResult.Error -> {
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = result.message,
                            sessionExpiredMessage = if (result.isUnauthorized) result.message else null
                        )
                    }
                }
            }
        }
    }

    fun clearSnackbar() = _listState.update { it.copy(snackbarMessage = null) }

    fun clearSessionExpired() {
        _listState.update { it.copy(sessionExpiredMessage = null) }
        _detailState.update { it.copy(sessionExpiredMessage = null) }
        _formState.update { it.copy(sessionExpiredMessage = null) }
    }

    fun clearFormSuccess() = _formState.update { it.copy(saveSuccessMessage = null) }
}
