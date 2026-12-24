package pl.bl3jzi.kampus.group;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public PagedModel<GroupResponse> findAll(Pageable pageable) {
        return new PagedModel<>(groupService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public GroupResponse findById(@PathVariable Integer id) {
        return groupService.findById(id);
    }

    @PostMapping
    public ResponseEntity<GroupResponse> create(@Valid @RequestBody CreateGroupRequest request) {
        GroupResponse group = groupService.create(request);
        return ResponseEntity.created(URI.create("/api/admin/groups/" + group.id())).body(group);
    }

    @PutMapping("/{id}")
    public GroupResponse update(@PathVariable Integer id, @Valid @RequestBody CreateGroupRequest request) {
        return groupService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        groupService.delete(id);
    }
}
