package com.careerapp.model;

/** An industry sector (e.g. Technology, Healthcare). Careers belong to one; students may prefer several. */
public class Sector extends NamedEntity {
    public Sector(int id, String name) {
        super(id, name);
    }
}
