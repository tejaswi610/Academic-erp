
import axios from "axios";

const api = axios.create({
    baseURL: "http://localhost:8080",
    withCredentials: true
});

let csrfToken = null;

// Fetch CSRF token from Spring Boot
export async function loadCsrfToken() {
    const response = await api.get("/api/auth/csrf");
    csrfToken = response.data.token;
    return csrfToken;
}

// Attach CSRF token to requests that modify data
api.interceptors.request.use((config) => {
    const method = config.method?.toLowerCase();

    if (["post", "put", "patch", "delete"].includes(method)) {
        if (csrfToken) {
            config.headers["X-XSRF-TOKEN"] = csrfToken;
        }
    }

    return config;
});

// Get logged-in user's information
export async function getCurrentUser() {
    const response = await api.get("/api/auth/me");
    return response.data;
}

// Get all courses
export async function getCourses() {
    const response = await api.get("/api/courses");
    return response.data;
}

// Update an existing course
export async function updateCourse(id, courseData) {
    const response = await api.put(`/api/courses/${id}`, courseData);
    return response.data;
}

// Delete an existing course
export async function deleteCourse(id) {
    await api.delete(`/api/courses/${id}`);
}

// Get prerequisite IDs for a course
export async function getCoursePrerequisites(courseId) {
    const response = await api.get(
        `/api/courses/${courseId}/prerequisites`
    );
    return response.data;
}

// Update prerequisites for a course
export async function updateCoursePrerequisites(courseId, prerequisiteIds) {
    const response = await api.put(
        `/api/courses/${courseId}/prerequisites`,
        { prerequisiteIds }
    );
    return response.data;
}
export async function logout() {
    await api.post("/logout");
    csrfToken = null;
}

export async function createCourse(courseData) {
    const response = await api.post("/api/courses", courseData);
    return response.data;
}
export async function getCourseDependents(courseId) {
    const response = await api.get(`/api/courses/${courseId}/dependents`);
    return response.data;
}

export function extractError(err) {
    const data = err?.response?.data;
    if (!data) return null;
    if (typeof data === "string") return data;
    return data.error || data.message || null;
}

export default api;
