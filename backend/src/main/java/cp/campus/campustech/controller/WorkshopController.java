package cp.campus.campustech.controller;

import cp.campus.campustech.dto.WorkshopRequest;
import cp.campus.campustech.dto.WorkshopResponse;
import cp.campus.campustech.dto.WorkshopStatusRequest;
import cp.campus.campustech.model.WorkshopStatus;
import cp.campus.campustech.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
@Tag(name = "Workshops", description = "Gestión del catálogo de talleres")
@SecurityRequirement(name = "bearerAuth")
public class WorkshopController {

    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Listar talleres", description = "Retorna el catálogo. Filtros opcionales: status y category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de talleres"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public List<WorkshopResponse> list(
            @RequestParam(required = false) WorkshopStatus status,
            @RequestParam(required = false) String category) {
        return workshopService.findAll(status, category);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Detalle de taller")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Taller encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public WorkshopResponse getById(@PathVariable Long id) {
        return workshopService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear taller")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Taller creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN")
    })
    public WorkshopResponse create(@Valid @RequestBody WorkshopRequest request) {
        return workshopService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Editar taller")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Taller actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public WorkshopResponse update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request) {
        return workshopService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar estado del taller")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "Estado inválido"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public WorkshopResponse updateStatus(@PathVariable Long id,
                                         @Valid @RequestBody WorkshopStatusRequest request) {
        return workshopService.updateStatus(id, request.getStatus());
    }
}
