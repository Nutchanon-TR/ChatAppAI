"use client";

import React from "react";
import { useLayout } from "../context/LayoutProvider";

export default function BreadCrumbComponent() {
    const { title } = useLayout();

    return (
        <nav aria-label="breadcrumb" className="w-full p-4 bg-gray-50 dark:bg-gray-800">
            <ol className="flex space-x-2 text-sm text-gray-500 dark:text-gray-400">
                <li>Home</li>
                <li>/</li>
                <li className="text-gray-900 dark:text-white font-semibold">{title}</li>
            </ol>
        </nav>
    );
}
