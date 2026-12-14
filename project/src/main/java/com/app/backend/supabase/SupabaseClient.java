package com.app.backend.supabase;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Thin Java wrapper around Supabase's PostgREST HTTP API.
 * Provides a fluent builder API that mirrors the official JS client so service
 * code stays readable:  supabase.from("users").select("*").eq("email", e).single()
 */
@Component
public class SupabaseClient {

    private final String baseUrl;
    private final String apiKey;
    private final RestTemplate rest;
    private final ObjectMapper mapper;

    public SupabaseClient(
            @Value("${supabase.url}") String baseUrl,
            @Value("${supabase.key}") String apiKey,
            RestTemplate rest,
            ObjectMapper mapper) {
        this.baseUrl = baseUrl;
        this.apiKey  = apiKey;
        this.rest    = rest;
        this.mapper  = mapper;
    }

    /** Start a query against a table. */
    public QueryBuilder from(String table) {
        return new QueryBuilder(table);
    }

    /** Call a Supabase RPC (stored procedure). */
    public RpcBuilder rpc(String functionName) {
        return new RpcBuilder(functionName);
    }

    // ─── common header factory ────────────────────────────────────────────────

    private HttpHeaders headers(boolean withRepresentation) {
        HttpHeaders h = new HttpHeaders();
        h.set("apikey",        apiKey);
        h.set("Authorization", "Bearer " + apiKey);
        h.setContentType(MediaType.APPLICATION_JSON);
        if (withRepresentation) {
            h.set("Prefer", "return=representation");
        }
        return h;
    }

    // =========================================================================
    //  QueryBuilder — fluent builder for table operations
    // =========================================================================
    public class QueryBuilder {
        private final String table;
        private String selectCols = "*";
        private final List<String> filters = new ArrayList<>();
        private String orderCol;
        private boolean orderAsc = true;

        QueryBuilder(String table) { this.table = table; }

        public QueryBuilder select(String cols) { this.selectCols = cols; return this; }

        public QueryBuilder eq(String col, Object val) {
            filters.add(col + "=eq." + val);
            return this;
        }

        public QueryBuilder neq(String col, Object val) {
            filters.add(col + "=neq." + val);
            return this;
        }

        public QueryBuilder order(String col, boolean ascending) {
            this.orderCol = col;
            this.orderAsc = ascending;
            return this;
        }

        /** Execute SELECT — returns all matching rows. */
        @SuppressWarnings("unchecked")
        public List<Map<String, Object>> execute() {
            String url = buildUrl();
            HttpEntity<Void> req = new HttpEntity<>(headers(false));
            try {
                ResponseEntity<String> resp = rest.exchange(url, HttpMethod.GET, req, String.class);
                return mapper.readValue(resp.getBody(), new TypeReference<>() {});
            } catch (Exception ex) {
                throw new RuntimeException("Supabase SELECT failed: " + ex.getMessage(), ex);
            }
        }

        /** Returns the first row or null. */
        public Map<String, Object> maybeSingle() {
            List<Map<String, Object>> rows = execute();
            return rows.isEmpty() ? null : rows.get(0);
        }

        /** Returns the first row or throws if none. */
        public Map<String, Object> single() {
            Map<String, Object> row = maybeSingle();
            if (row == null) throw new RuntimeException("Expected single row but found none");
            return row;
        }

        /** INSERT one row (map), returns inserted row. */
        public Map<String, Object> insert(Map<String, Object> body) {
            String url = baseUrl + "/rest/v1/" + table;
            try {
                String json = mapper.writeValueAsString(body);
                HttpEntity<String> req = new HttpEntity<>(json, headers(true));
                ResponseEntity<String> resp = rest.exchange(url, HttpMethod.POST, req, String.class);
                List<Map<String, Object>> rows = mapper.readValue(resp.getBody(), new TypeReference<>() {});
                return rows.isEmpty() ? new HashMap<>() : rows.get(0);
            } catch (Exception ex) {
                throw new RuntimeException("Supabase INSERT failed: " + ex.getMessage(), ex);
            }
        }

        /** UPDATE rows matching current filters, returns updated row. */
        public Map<String, Object> update(Map<String, Object> body) {
            String url = buildUrl();
            try {
                String json = mapper.writeValueAsString(body);
                HttpEntity<String> req = new HttpEntity<>(json, headers(true));
                ResponseEntity<String> resp = rest.exchange(url, HttpMethod.PATCH, req, String.class);
                List<Map<String, Object>> rows = mapper.readValue(resp.getBody(), new TypeReference<>() {});
                return rows.isEmpty() ? new HashMap<>() : rows.get(0);
            } catch (Exception ex) {
                throw new RuntimeException("Supabase UPDATE failed: " + ex.getMessage(), ex);
            }
        }

        /** DELETE rows matching current filters. */
        public void delete() {
            String url = buildUrl();
            HttpEntity<Void> req = new HttpEntity<>(headers(false));
            try {
                rest.exchange(url, HttpMethod.DELETE, req, String.class);
            } catch (Exception ex) {
                throw new RuntimeException("Supabase DELETE failed: " + ex.getMessage(), ex);
            }
        }

        private String buildUrl() {
            StringBuilder sb = new StringBuilder(baseUrl)
                    .append("/rest/v1/").append(table)
                    .append("?select=").append(selectCols);
            for (String f : filters) sb.append("&").append(f);
            if (orderCol != null) {
                sb.append("&order=").append(orderCol).append(orderAsc ? ".asc" : ".desc");
            }
            return sb.toString();
        }
    }

    // =========================================================================
    //  RpcBuilder — calls a Supabase stored-procedure via POST /rest/v1/rpc/fn
    // =========================================================================
    public class RpcBuilder {
        private final String functionName;

        RpcBuilder(String functionName) { this.functionName = functionName; }

        /** Execute RPC with the given parameters, return the raw result. */
        public Object execute(Map<String, Object> params) {
            String url = baseUrl + "/rest/v1/rpc/" + functionName;
            try {
                String json = mapper.writeValueAsString(params);
                HttpEntity<String> req = new HttpEntity<>(json, headers(false));
                ResponseEntity<String> resp = rest.exchange(url, HttpMethod.POST, req, String.class);
                return mapper.readValue(resp.getBody(), Object.class);
            } catch (HttpClientErrorException ex) {
                throw new RuntimeException("Supabase RPC error [" + functionName + "]: " + ex.getResponseBodyAsString(), ex);
            } catch (Exception ex) {
                throw new RuntimeException("Supabase RPC failed [" + functionName + "]: " + ex.getMessage(), ex);
            }
        }
    }
}
