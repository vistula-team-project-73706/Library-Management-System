# Presentation

This folder contains the material for the team presentation of the Library Management System
(Team Project - IT, Vistula University).

Deadline: **Wednesday 9 December 2026, 23:59 (Warsaw time)** - `.pptx` with speaker notes and a YouTube video.

## Folder structure

```
presentation/
├── README.md                     this file
├── Library-Management-System.pptx   final slides (with speaker notes)
├── database-slides.pdf           database part slides (Jishnu)
└── screenshots/                  images used in the slides
```

`screenshots/` in the project root is for the README (screenshots of the application pages).
`presentation/screenshots/` is for everything used in the slides.

## Screenshot names

Use lowercase names with hyphens and start with the part of the presentation:

| Part | Presenter | Example file names |
|---|---|---|
| MVC, controllers, services, pages | Aron Palamoottil Biju (73706) | `mvc-home-page.png`, `mvc-books-list.png`, `mvc-validation-error.png` |
| Database design, keys, SELECT / INSERT | Jishnu Krishna Menon (72987) | `db-pgadmin-tables.png`, `db-books-data.png`, `db-fk-error.png` |
| JPA, UPDATE / DELETE, JOIN, transactions | Manuel Vazhakal (74143) | `jpa-join-query.png`, `jpa-move-and-delete.png`, `jpa-tests-passed.png` |

Before adding a screenshot, check that it does not show a password, a private email
or other personal information.

## Speaker notes

- Database part: [`../docs/database-presentation.md`](../docs/database-presentation.md)
- Spring Data JPA and transactions part: [`../docs/jpa-presentation.md`](../docs/jpa-presentation.md)

## Video

YouTube link: _to be added_

## How to add files

```
git checkout <your branch>
git pull origin main
(copy the images into presentation/screenshots/)
git add presentation
git commit -m "Add presentation screenshots"
git push
```

Then open a Pull Request into `main`.
