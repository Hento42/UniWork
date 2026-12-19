package uk.ac.bham.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class SignedSortFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        String[] sort = request.getParameterValues("sort");
        if (sort == null) {
            chain.doFilter(request, response);
            return;
        }
        String[] rewritten = rewrite(sort);
        HttpServletRequestWrapper wrapped = new HttpServletRequestWrapper(request) {
            @Override
            public String getParameter(String name) {
                if (!"sort".equals(name)) return super.getParameter(name);
                return rewritten.length > 0 ? rewritten[0] : null;
            }

            @Override
            public String[] getParameterValues(String name) {
                return "sort".equals(name) ? rewritten : super.getParameterValues(name);
            }

            @Override
            public Map<String, String[]> getParameterMap() {
                Map<String, String[]> map = new HashMap<>(super.getParameterMap());
                map.put("sort", rewritten);
                return map;
            }
        };
        chain.doFilter(wrapped, response);
    }

    // ["-startedAt,+title"] becomes ["startedAt,desc", "title,asc"].
    // ["title,desc"] stays as it is.
    static String[] rewrite(String[] values) {
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value.isEmpty() || (value.charAt(0) != '+' && value.charAt(0) != '-' && value.charAt(0) != ' ')) {
                result.add(value);
                continue;
            }
            for (String part : value.split(",")) {
                String field = part.trim();
                if (field.charAt(0) == '-'){
                    result.add(field.substring(1)+",desc");
                }
                else if (!field.isEmpty()) {
                    if (field.charAt(0) == '+') {
                        result.add(field.substring(1)+",asc");
                    }
                    else {
                        result.add(field+",asc");
                    }
                }
            }
        }
        return result.toArray(new String[0]);
    }
}