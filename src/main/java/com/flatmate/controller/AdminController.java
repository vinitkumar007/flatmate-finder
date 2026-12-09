    @GetMapping("/listings/{id}")
    public Listing listing(@PathVariable Long id) {
        return listings.findById(id).orElseThrow(() -> new ApiException(404, "Listing nahi mili"));
    }

    @PostMapping("/listings/{id}/remove")
    @Transactional
    public Map<String, String> removeListing(@PathVariable Long id) {
        Listing l = listings.findById(id).orElseThrow(() -> new ApiException(404, "Listing nahi mili"));
        l.setStatus("REMOVED");
        return Map.of("message", "Listing hata di gayi");
    }