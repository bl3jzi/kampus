package pl.bl3jzi.kampus.common;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Integer id) {
        super("%s %d not found".formatted(resource, id));
    }
}
