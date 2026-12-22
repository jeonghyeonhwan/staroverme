package starsoverme.domain.admin.page;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class AdminPagination {
    private Integer page;
    private Integer size;
    private Integer totalPage;
    private Integer currentElements;
    private Long totalElements;
}
