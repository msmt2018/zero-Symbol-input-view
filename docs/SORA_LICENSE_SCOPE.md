# Project Core Modules and Sora Editor License Boundary

## 1. Project ownership and development scope

The following three modules are the core development deliverables of the Zero Symbol Input View project:

- `:zero-Symbol-input-view` — the legacy V1 symbol-input implementation retained for compatibility, migration and integration testing.
- `:zero-symbol-input-view-v2` — the Android View-based V2 symbol drawer library.
- `:zero-symbol-input-view-v2-compose` — the independent Jetpack Compose V2 symbol drawer library.

Their project purpose is to develop, maintain and distribute reusable symbol-input controls, symbol groups and management UI, drawer interaction, editor-neutral action contracts, persistence, configuration and integration adapters. They are not the Sora Editor project, are not intended to replace Sora Editor, and do not claim ownership of Sora Editor source code.

## 2. Why Sora Editor appears in this repository

Sora Editor is used as an editor engine in the repository's demo, sample and integration-test environment so that symbol controls can be exercised against a real code editor. The legacy V1 module also has an explicit project dependency on the in-repository editor/language projects for its existing integration path.

This use is for validating symbol-input behavior and editor integration, including operations such as inserting symbols and dispatching editor actions. It does not mean that the three symbol-input modules are derived from, or form part of, the Sora Editor core. V2 is designed around editor-neutral contracts: a host application supplies the adapter that maps symbol actions to its own editor.

## 3. Separate copyright and license scopes

The project's own original source code in the three symbol-input modules is licensed under the GNU General Public License, version 3 (GPL-3.0), as stated by the applicable project license and file notices.

Sora Editor is a separate upstream project maintained by its respective authors and is published under the GNU Lesser General Public License, version 2.1 (LGPL-2.1), according to its upstream repository. Sora Editor source files, binaries, and any other third-party components retain their own copyright and license terms. This repository does not relicense Sora Editor, and the project's GPL-3.0 notice must not be read as changing the license of Sora Editor or other third-party components.

Accordingly, the presence or use of Sora Editor for sample and integration testing does not, by itself, turn the independently authored symbol-input implementation into Sora Editor code. Conversely, this statement is not a blanket exemption from third-party license obligations: when a build, distribution or application includes or links Sora Editor, the applicable LGPL-2.1 requirements for that Sora component must still be observed. Review the exact source, dependency and distribution form when determining compliance.

## 4. No change to upstream rights

All Sora Editor names, copyrights, notices and license texts remain attributable to their respective upstream owners. Do not remove or replace upstream notices. The project license applies only to material that this project is entitled to license under GPL-3.0.

## 5. Upstream reference

- Sora Editor repository: https://github.com/Rosemoe/sora-editor
- Sora Editor upstream license: https://github.com/Rosemoe/sora-editor/blob/main/LICENSE
- GNU GPL-3.0: https://www.gnu.org/licenses/gpl-3.0.html
- GNU LGPL-2.1: https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html

This document describes the project's intended code and dependency boundaries. It is not legal advice and does not replace a file-by-file provenance and distribution review.
