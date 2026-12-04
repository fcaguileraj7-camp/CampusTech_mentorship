package cp.campus.campustech.service;

import cp.campus.campustech.dto.WorkshopRequest;
import cp.campus.campustech.dto.WorkshopResponse;
import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.model.WorkshopStatus;
import cp.campus.campustech.repository.WorkshopRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.function.Function;

@Service
public class WorkshopService {

    private final WorkshopRepository workshopRepository;

    /**
     * INTEGRACIÓN CON JUAN PABLO (módulo de inscripciones):
     * Este Function recibe el workshopId y devuelve los cupos disponibles.
     * Juan Pablo debe reemplazar esta implementación registrando un bean
     * que inyecte EnrollmentRepository y calcule:
     *   maxCapacity - countByWorkshopId(workshopId)
     *
     * Mientras el módulo de inscripciones no esté integrado, se devuelve
     * maxCapacity como valor provisional (0 inscripciones).
     */
    private final Function<Long, Integer> availableSpotsProvider;

    public WorkshopService(WorkshopRepository workshopRepository) {
        this.workshopRepository = workshopRepository;
        // Proveedor provisional: sin inscripciones aún → cupos = maxCapacity
        this.availableSpotsProvider = id ->
                workshopRepository.findById(id)
                        .map(Workshop::getMaxCapacity)
                        .orElse(0);
    }

    /**
     * Constructor alternativo para que Juan Pablo inyecte su proveedor real.
     * Ejemplo de uso en su módulo:
     *   new WorkshopService(workshopRepository, id -> maxCapacity - enrollmentRepo.countByWorkshopId(id))
     */
    public WorkshopService(WorkshopRepository workshopRepository,
                           Function<Long, Integer> availableSpotsProvider) {
        this.workshopRepository = workshopRepository;
        this.availableSpotsProvider = availableSpotsProvider;
    }

    public List<WorkshopResponse> findAll(WorkshopStatus status, String category) {
        List<Workshop> workshops;

        if (status != null && category != null) {
            workshops = workshopRepository.findByStatusAndCategory(status, category);
        } else if (status != null) {
            workshops = workshopRepository.findByStatus(status);
        } else if (category != null) {
            workshops = workshopRepository.findByCategory(category);
        } else {
            workshops = workshopRepository.findAll();
        }

        return workshops.stream().map(this::toResponse).toList();
    }

    public WorkshopResponse findById(Long id) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Taller no encontrado con id: " + id));
        return toResponse(workshop);
    }

    public WorkshopResponse create(WorkshopRequest request) {
        Workshop workshop = new Workshop(
                request.getTitle(),
                request.getDescription(),
                request.getMentorName(),
                request.getCategory(),
                request.getScheduledAt(),
                request.getMaxCapacity()
        );
        return toResponse(workshopRepository.save(workshop));
    }

    public WorkshopResponse update(Long id, WorkshopRequest request) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Taller no encontrado con id: " + id));

        workshop.setTitle(request.getTitle());
        workshop.setDescription(request.getDescription());
        workshop.setMentorName(request.getMentorName());
        workshop.setCategory(request.getCategory());
        workshop.setScheduledAt(request.getScheduledAt());
        workshop.setMaxCapacity(request.getMaxCapacity());

        return toResponse(workshopRepository.save(workshop));
    }

    public WorkshopResponse updateStatus(Long id, WorkshopStatus newStatus) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Taller no encontrado con id: " + id));
        workshop.setStatus(newStatus);
        return toResponse(workshopRepository.save(workshop));
    }

    private WorkshopResponse toResponse(Workshop w) {
        int spots = availableSpotsProvider.apply(w.getId());
        return new WorkshopResponse(
                w.getId(), w.getTitle(), w.getDescription(), w.getMentorName(),
                w.getCategory(), w.getScheduledAt(), w.getMaxCapacity(), spots, w.getStatus()
        );
    }
}
