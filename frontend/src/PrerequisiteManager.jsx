
import { useEffect, useState } from "react";
import {
    getCoursePrerequisites,
    updateCoursePrerequisites
} from "./api";

function PrerequisiteManager({ course, courses, isAdmin, onClose }) {
    const [selectedIds, setSelectedIds] = useState([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    useEffect(() => {
        async function loadPrerequisites() {
            try {
                const ids = await getCoursePrerequisites(course.id);
                setSelectedIds(ids || []);
            } catch (err) {
                setError(
                    err.response?.data?.message ||
                    "Could not load prerequisites."
                );
            } finally {
                setLoading(false);
            }
        }

        loadPrerequisites();
    }, [course.id]);

    function handleCheckboxChange(prerequisiteId, checked) {
        setSelectedIds((previous) => {
            if (checked) {
                return [...previous, prerequisiteId];
            }

            return previous.filter((id) => id !== prerequisiteId);
        });

        setMessage("");
        setError("");
    }

    async function handleSave() {
        setSaving(true);
        setError("");
        setMessage("");

        try {
            await updateCoursePrerequisites(course.id, selectedIds);
            setMessage("Prerequisites updated successfully.");
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Could not update prerequisites. Check for circular dependencies."
            );
        } finally {
            setSaving(false);
        }
    }

    const availableCourses = courses.filter(
        (item) => item.id !== course.id
    );

    return (
        <div className="prerequisite-overlay">
            <div className="prerequisite-modal">
                <div className="prerequisite-header">
                    <div>
                        <h2>Prerequisites</h2>
                        <p>
                            {course.courseCode} - {course.name}
                        </p>
                    </div>

                    <button
                        type="button"
                        className="close-button"
                        onClick={onClose}
                    >
                        ×
                    </button>
                </div>

                <p className="prerequisite-description">
                    Select the courses that must be completed before this course.
                </p>

                {error && <p className="error">{error}</p>}
                {message && <p className="success">{message}</p>}

                {loading ? (
                    <p>Loading prerequisites...</p>
                ) : availableCourses.length === 0 ? (
                    <p className="empty-state">
                        No other courses are available.
                    </p>
                ) : (
                    <div className="prerequisite-list">
                        {availableCourses.map((item) => (
                            <label
                                key={item.id}
                                className="prerequisite-option"
                            >
                                <input
                                    type="checkbox"
                                    checked={selectedIds.includes(item.id)}
                                    disabled={!isAdmin}
                                    onChange={(event) =>
                                        handleCheckboxChange(
                                            item.id,
                                            event.target.checked
                                        )
                                    }
                                />

                                <span>
                                    <strong>{item.courseCode}</strong>
                                    {" - "}
                                    {item.name}
                                </span>
                            </label>
                        ))}
                    </div>
                )}

                <div className="prerequisite-actions">
                    {isAdmin && (
                        <button
                            type="button"
                            className="save-button"
                            onClick={handleSave}
                            disabled={loading || saving}
                        >
                            {saving ? "Saving..." : "Save Prerequisites"}
                        </button>
                    )}

                    <button
                        type="button"
                        className="cancel-button"
                        onClick={onClose}
                    >
                        Close
                    </button>
                </div>
            </div>
        </div>
    );
}

export default PrerequisiteManager;
