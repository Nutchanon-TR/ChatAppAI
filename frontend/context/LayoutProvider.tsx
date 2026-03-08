"use client";

import React, { createContext, useContext, useState } from "react";

interface LayoutContextType {
    title: string;
    changeTitle: (newTitle: string) => void;
}

const LayoutContext = createContext<LayoutContextType | undefined>(undefined);

export function LayoutProvider({ children }: { children: React.ReactNode }) {
    const [title, setTitle] = useState("Home");

    const changeTitle = (newTitle: string) => {
        setTitle(newTitle);
    };

    return (
        <LayoutContext.Provider value={{ title, changeTitle }}>
            {children}
        </LayoutContext.Provider>
    );
}

export function useLayout() {
    const context = useContext(LayoutContext);
    if (context === undefined) {
        throw new Error("useLayout must be used within a LayoutProvider");
    }
    return context;
}
