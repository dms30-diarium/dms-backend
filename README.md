Read this in: [English](README.md) | [Svenska](README_sv_SE.md)


# DMS Backend

## About the Project

DMS Backend is an open-source project that provides backend components for a Document Management System (DMS).

The project is developed in **Java** and uses **Apache Maven** for building and packaging.

The solution is divided into separate modules for core functionality and packaging.

The project is intended to be used alongside **DMS Frontend**, which demonstrates how an Angular-based user interface can be deployed on the Nuxeo Platform.

## Technology and Architecture

The project uses the following technologies:

- **Java:** Programming language for the backend components.
- **Apache Maven:** Build and packaging tool.
- **Modular architecture:** Separation of core functionality and deployment packaging.

The project consists of two main modules:

- **`dms-backend-core`** – Module containing the core functionality of the backend components.
- **`dms-backend-package`** – Module responsible for packaging and distribution.

The modular structure allows backend functionality to be developed and maintained independently of the packaging process.

## Prerequisites

The following are required to build the project:

- Java Development Kit (JDK).
- Apache Maven.
- Access to any required external Maven dependencies.

**Note:** The exact JDK version and any requirements for private dependencies must be verified against the project's Maven configuration.

## Installation and Build

### Clone the Project

```bash
git clone https://github.com/dms30-diarium/dms-backend.git
cd dms-backend
```

### Build the Project with Maven

```bash
mvn clean install
```

The build process uses the project's root `pom.xml` file and includes the modules defined in the Maven configuration.

## Use Cases

The project can serve as a technical foundation for:

- Developing backend components for document management systems.
- Extending and customizing functionality to meet specific business requirements.
- Modular development and packaging of Java components.
- Integration with frontend applications and document management platforms.

## Project Scope

DMS Backend provides a modular structure for developing and packaging backend components.

The project should not be considered a complete document or case management system, but rather a technical foundation for further development.

## License

The project is publicly available on GitHub.

**TODO:** Verify which license applies to the project and update this section with the correct licensing information.

## Contributing

Contributions to the continued development of the project are welcome. You can contribute by reporting bugs, suggesting improvements, developing new functionality, or improving the documentation.

### How to Contribute

1. Create a **fork** of the project on GitHub.
2. Create a new **branch** for your changes.
3. Implement and test your changes.
4. Submit a **Pull Request** with a clear description of the changes.

### Reporting Bugs and Suggesting Improvements

Use GitHub Issues to:

- Report bugs and technical issues.
- Suggest new features or improvements.
- Discuss technical solutions and development ideas.
- Propose improvements to the documentation.

When reporting an issue, please include a description of the problem, steps to reproduce it, and the expected outcome.

All contributions should follow the project's existing code structure and development principles.

## Source Code

The project's source code is available on GitHub:

[dms30-diarium/dms-backend](https://github.com/dms30-diarium/dms-backend)

