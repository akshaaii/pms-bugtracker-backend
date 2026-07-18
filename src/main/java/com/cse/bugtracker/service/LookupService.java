package com.cse.bugtracker.service;

import com.cse.bugtracker.entity.BugModule;
import com.cse.bugtracker.entity.Employee;
import com.cse.bugtracker.entity.Project;
import com.cse.bugtracker.exception.ResourceNotFoundException;
import com.cse.bugtracker.repository.BugModuleRepository;
import com.cse.bugtracker.repository.EmployeeRepository;
import com.cse.bugtracker.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** Backs the dropdown endpoints: projects, modules-by-project, developers list. */
@Service
public class LookupService {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private BugModuleRepository moduleRepository;
    @Autowired private EmployeeRepository employeeRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public List<BugModule> getModulesByProject(String projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("PROJECT_NOT_FOUND", "No project found with the given project_id");
        }
        return moduleRepository.findByProjectId(projectId);
    }

    public List<Employee> getDevelopers() {
        return employeeRepository.findByRole("Sr. Developer");
    }
}
