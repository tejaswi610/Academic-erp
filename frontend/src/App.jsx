import { useEffect, useState } from "react";

import {
  loadCsrfToken,
  getCurrentUser,
  getCourses,
  createCourse,
  updateCourse,
  deleteCourse,
  getCourseDependents,
  extractError,
  logout
} from "./api";

import "./App.css";
import PrerequisiteManager from "./PrerequisiteManager";

const emptyCourse = {
  courseCode: "",
  name: "",
  description: "",
  year: "",
  term: "",
  faculty: "",
  credits: "",
  capacity: ""
};

function App() {
  const [user, setUser] = useState(null);
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const [editingId, setEditingId] = useState(null);
  const [isCreating, setIsCreating] = useState(false);

  const [formData, setFormData] = useState(emptyCourse);
  const [saving, setSaving] = useState(false);

  const [managingCourse, setManagingCourse] = useState(null);

  // Refresh the course list
  async function refreshCourses() {
    const data = await getCourses();
    setCourses(Array.isArray(data) ? data : data.content || []);
  }

  // Logout
  async function handleLogout() {
    try {
      await logout();
      window.location.href = "/";
    } catch (err) {
      console.error("Logout failed:", err);
      setError("Could not log out. Please try again.");
    }
  }

  // Initialize dashboard
  useEffect(() => {
    async function initializeDashboard() {
      try {
        await loadCsrfToken();

        const currentUser = await getCurrentUser();
        setUser(currentUser);

        await refreshCourses();

      } catch (err) {
        console.error("Dashboard initialization failed:", err);

        if (
            err.response?.status === 401 ||
            err.response?.status === 403
        ) {
          setUser(null);
        } else {
          setError(
              `Backend error: ${
                  extractError(err) ||
                  err.message ||
                  "Unknown error"
              }`
          );
        }
      } finally {
        setLoading(false);
      }
    }

    initializeDashboard();
  }, []);

  // Start creating a new course
  function startCreating() {
    setIsCreating(true);
    setEditingId(null);
    setFormData({ ...emptyCourse });

    setMessage("");
    setError("");

    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  // Start editing an existing course
  function startEditing(course) {
    setIsCreating(false);
    setEditingId(course.id);

    setFormData({
      courseCode: course.courseCode ?? "",
      name: course.name ?? "",
      description: course.description ?? "",
      year: course.year ?? "",
      term: course.term ?? "",
      faculty: course.faculty ?? "",
      credits: course.credits ?? "",
      capacity: course.capacity ?? ""
    });

    setMessage("");
    setError("");

    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  // Cancel create or edit
  function cancelEditing() {
    setEditingId(null);
    setIsCreating(false);
    setFormData({ ...emptyCourse });
    setError("");
  }

  // Handle form inputs
  function handleInputChange(event) {
    const { name, value } = event.target;

    setFormData(previous => ({
      ...previous,
      [name]: value
    }));
  }

  // Create or update a course
  async function handleCourseSubmit(event) {
    event.preventDefault();

    setSaving(true);
    setError("");
    setMessage("");

    try {
      const courseData = {
        ...formData,
        year: Number(formData.year),
        term: Number(formData.term),
        credits: Number(formData.credits),
        capacity: Number(formData.capacity)
      };

      if (isCreating) {
        await createCourse(courseData);
        setMessage("Course created successfully.");
      } else {
        await updateCourse(editingId, courseData);
        setMessage("Course updated successfully.");
      }

      setEditingId(null);
      setIsCreating(false);
      setFormData({ ...emptyCourse });

      await refreshCourses();

    } catch (err) {
      console.error("Course save failed:", err);

      setError(
          extractError(err) ||
          (
              isCreating
                  ? "Unable to create course. Please check the entered values."
                  : "Unable to update course. Please check the entered values."
          )
      );
    } finally {
      setSaving(false);
    }
  }

  // Delete a course
  async function handleDelete(course) {
    // Find courses that list this course as a prerequisite, so the admin
    // can see what the delete will cascade to.
    let dependents = [];
    try {
      dependents = await getCourseDependents(course.id);
    } catch (err) {
      console.error("Could not load dependent courses:", err);
    }

    const warning = dependents.length > 0
        ? `\n\nThis course is a prerequisite of: ${dependents.join(", ")}.` +
        `\nIt will be removed from their prerequisite lists.`
        : "";

    const confirmed = window.confirm(
        `Are you sure you want to delete ${course.name} (${course.courseCode})?` +
        warning
    );

    if (!confirmed) return;

    setError("");
    setMessage("");

    try {
      await deleteCourse(course.id);

      setMessage("Course deleted successfully.");

      if (editingId === course.id) {
        cancelEditing();
      }

      if (managingCourse?.id === course.id) {
        setManagingCourse(null);
      }

      await refreshCourses();

    } catch (err) {
      console.error("Course deletion failed:", err);

      setError(
          extractError(err) ||
          "Unable to delete course."
      );
    }
  }

  // Loading screen
  if (loading) {
    return (
        <div className="center-screen">
          <p>Loading Academic ERP...</p>
        </div>
    );
  }

  // Login screen
  if (!user) {
    return (
        <div className="login-screen">
          <div className="login-card">

            <div className="logo">A</div>

            <h1>Academic ERP</h1>
            <p>Course Management Portal</p>

            {error && <p className="error">{error}</p>}

            <a
                className="login-button"
                href="http://localhost:8080/oauth2/authorization/google"
            >
              Sign in with Google
            </a>

          </div>
        </div>
    );
  }

  const isAdmin = user.role === "ADMIN";

  return (
      <div className="app">

        {/* Header */}
        <header className="topbar">

          <div>
            <h2>Academic ERP</h2>
            <span>Course Management</span>
          </div>

          <div className="user-info">

            <div>
              <strong>{user.name}</strong>
              <p>{user.email}</p>
            </div>

            <button
                onClick={handleLogout}
                className="logout-button"
            >
              Logout
            </button>

            <span className={`role ${user.role.toLowerCase()}`}>
                        {user.role}
                    </span>

          </div>

        </header>

        {/* Dashboard */}
        <main className="dashboard">

          {/* Welcome section */}
          <section className="welcome">

            <div>
              <h1>Welcome, {user.name}!</h1>

              <p>
                {isAdmin
                    ? "You can create, view, update and delete courses."
                    : "You can view the available courses."
                }
              </p>
            </div>

            <div className="course-count">
              <span>Total courses</span>
              <strong>{courses.length}</strong>
            </div>

          </section>

          {/* Success and error messages */}
          {message && <p className="success">{message}</p>}
          {error && <p className="error">{error}</p>}

          {/* Create or Edit Course Form */}
          {isAdmin && (isCreating || editingId !== null) && (

              <section className="edit-section">

                <h2>
                  {isCreating
                      ? "Create New Course"
                      : "Edit Course"
                  }
                </h2>

                <p>
                  {isCreating
                      ? "Enter the details for the new course."
                      : "Update the course details below."
                  }
                </p>

                <form onSubmit={handleCourseSubmit}>

                  <div className="form-grid">

                    <label>
                      Course Code
                      <input
                          name="courseCode"
                          value={formData.courseCode}
                          onChange={handleInputChange}
                          required
                          maxLength="20"
                      />
                    </label>

                    <label>
                      Course Name
                      <input
                          name="name"
                          value={formData.name}
                          onChange={handleInputChange}
                          required
                      />
                    </label>

                    <label>
                      Year
                      <input
                          type="number"
                          name="year"
                          value={formData.year}
                          onChange={handleInputChange}
                          required
                          min="1"
                      />
                    </label>

                    <label>
                      Term
                      <input
                          name="term"
                          value={formData.term}
                          onChange={handleInputChange}
                          required
                      />
                    </label>

                    <label>
                      Faculty
                      <input
                          name="faculty"
                          value={formData.faculty}
                          onChange={handleInputChange}
                      />
                    </label>

                    <label>
                      Credits
                      <input
                          type="number"
                          name="credits"
                          value={formData.credits}
                          onChange={handleInputChange}
                          required
                          min="1"
                      />
                    </label>

                    <label>
                      Capacity
                      <input
                          type="number"
                          name="capacity"
                          value={formData.capacity}
                          onChange={handleInputChange}
                          required
                          min="1"
                      />
                    </label>

                    <label className="full-width">
                      Description
                      <textarea
                          name="description"
                          value={formData.description}
                          onChange={handleInputChange}
                          rows="3"
                      />
                    </label>

                  </div>

                  <div className="form-actions">

                    <button
                        type="submit"
                        className="save-button"
                        disabled={saving}
                    >
                      {saving
                          ? "Saving..."
                          : isCreating
                              ? "Create Course"
                              : "Save Changes"
                      }
                    </button>

                    <button
                        type="button"
                        className="cancel-button"
                        onClick={cancelEditing}
                        disabled={saving}
                    >
                      Cancel
                    </button>

                  </div>

                </form>

              </section>
          )}

          {/* Courses section */}
          <section className="courses-section">

            <div className="section-heading">

              <div>
                <h2>Courses</h2>
                <p>Available courses in the academic system</p>
              </div>

              {isAdmin && (
                  <button
                      className="create-button"
                      onClick={startCreating}
                  >
                    + Create Course
                  </button>
              )}

            </div>

            {courses.length === 0 ? (

                <div className="empty-state">
                  No courses found.
                </div>

            ) : (

                <div className="table-container">

                  <table>

                    <thead>
                    <tr>
                      <th>ID</th>
                      <th>Course Code</th>
                      <th>Course Name</th>
                      <th>Year</th>
                      <th>Term</th>
                      <th>Faculty</th>
                      <th>Credits</th>
                      <th>Actions</th>
                    </tr>
                    </thead>

                    <tbody>

                    {courses.map(course => (

                        <tr key={course.id}>

                          <td>{course.id}</td>
                          <td>{course.courseCode}</td>
                          <td>{course.name}</td>
                          <td>{course.year}</td>
                          <td>{course.term}</td>
                          <td>{course.faculty}</td>
                          <td>{course.credits}</td>

                          <td className="action-cell">

                            <button
                                className="prerequisite-button"
                                onClick={() =>
                                    setManagingCourse(course)
                                }
                            >
                              Prerequisites
                            </button>

                            {isAdmin && (
                                <>

                                  <button
                                      className="edit-button"
                                      onClick={() =>
                                          startEditing(course)
                                      }
                                  >
                                    Edit
                                  </button>

                                  <button
                                      className="delete-button"
                                      onClick={() =>
                                          handleDelete(course)
                                      }
                                  >
                                    Delete
                                  </button>

                                </>
                            )}

                          </td>

                        </tr>

                    ))}

                    </tbody>

                  </table>

                </div>

            )}

          </section>

          {/* Prerequisite Manager */}
          {managingCourse && (

              <PrerequisiteManager
                  course={managingCourse}
                  courses={courses}
                  isAdmin={isAdmin}
                  onClose={() => setManagingCourse(null)}
              />

          )}

        </main>

      </div>
  );
}

export default App;