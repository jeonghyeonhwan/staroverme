// 작성자 : 박지훈, 작성일 : 2026-12-22
// SCR-08 게시글 작성 · SCR-10 게시글 수정
// BE : POST /api/posts, PUT /api/posts/{postId} (multipart : request + representativePhoto + photoList)
(() => {
    const MAX_PHOTO_COUNT = 9;
    const MAX_FILE_SIZE = 10 * 1024 * 1024;     // 서버 설정 : 사진 1장 10MB
    const MAX_TOTAL_SIZE = 49 * 1024 * 1024;    // 서버 설정 : 한 번에 50MB (글 내용 몫으로 1MB 남김)
    const EXTENSION_REGEX = /\.(jpg|jpeg|png|webp)$/i;
    const MAX_ISO = 2147483647;

    const form = document.getElementById("postForm");
    const postId = form.dataset.postId;         // 작성 화면이면 undefined
    const byId = (id) => document.getElementById(id);
    const valueOf = (id) => byId(id).value.trim();

    /* ---------- 사진 ---------- */

    // 사진 하나 : {url, photoId}는 저장된 사진, {url, file}은 새로 고른 사진
    let representative = null;
    let photoList = [];
    const deletePhotoIdList = [];

    document.querySelectorAll("#savedPhotoList li").forEach(item => {
        const photo = {photoId: Number(item.dataset.photoId), url: item.dataset.photoUrl};
        if (item.dataset.representative === "true") {
            representative = photo;
        } else {
            photoList.push(photo);
        }
    });

    function showPhotoError(message) {
        FieldMsg.show("photo", message);
    }

    function isSameFile(a, b) {
        return a.name === b.name && a.size === b.size && a.lastModified === b.lastModified;
    }

    // 문제가 있으면 안내 문구, 없으면 ""
    function checkFile(file) {
        if (!EXTENSION_REGEX.test(file.name)) {
            return "jpg, jpeg, png, webp 사진만 올릴 수 있습니다.";
        }
        if (file.size === 0) {
            return "사진 파일이 비어 있습니다.";
        }
        if (file.size > MAX_FILE_SIZE) {
            return "사진은 한 장에 10MB까지 올릴 수 있습니다.";
        }
        const selectedList = [representative, ...photoList].filter(photo => photo?.file);
        if (selectedList.some(photo => isSameFile(photo.file, file))) {
            return "이미 추가한 사진입니다.";
        }
        return "";
    }

    function setRepresentative(file) {
        const message = checkFile(file);
        showPhotoError(message);
        if (!message) {
            representative = {file, url: URL.createObjectURL(file)};
            renderPhotos();
        }
    }

    function addPhotos(fileList) {
        let message = "";
        for (const file of fileList) {
            if (photoList.length >= MAX_PHOTO_COUNT) {
                message = `추가 사진은 최대 ${MAX_PHOTO_COUNT}장까지 올릴 수 있습니다.`;
                break;
            }
            const fileMessage = checkFile(file);
            if (fileMessage) {
                message = `${file.name} : ${fileMessage}`;
            } else {
                photoList.push({file, url: URL.createObjectURL(file)});
            }
        }
        showPhotoError(message);
        renderPhotos();
    }

    // 추가 사진을 대표로 바꿈 (대표였던 사진은 추가 사진으로 내려감)
    function promote(photo) {
        const index = photoList.indexOf(photo);
        if (representative) {
            photoList[index] = representative;
        } else {
            photoList.splice(index, 1);
        }
        representative = photo;
        renderPhotos();
    }

    function removeRepresentative() {
        if (representative.photoId) {
            deletePhotoIdList.push(representative.photoId);
        }
        representative = null;
        renderPhotos();
    }

    function removePhoto(photo) {
        if (photo.photoId) {
            deletePhotoIdList.push(photo.photoId);
        }
        photoList = photoList.filter(other => other !== photo);
        renderPhotos();
    }

    function createPhotoItem(photo, onRemove) {
        const item = document.createElement("div");
        item.className = "post-photo-item";

        const img = document.createElement("img");
        img.src = photo.url;
        img.alt = photo.file ? photo.file.name : "저장된 사진";
        img.onerror = () => { img.hidden = true; };

        const removeButton = document.createElement("button");
        removeButton.type = "button";
        removeButton.className = "post-photo-remove";
        removeButton.textContent = "×";
        removeButton.setAttribute("aria-label", "사진 삭제");
        removeButton.addEventListener("click", onRemove);

        item.append(img, removeButton);
        return item;
    }

    function renderPhotos() {
        const representativeBox = byId("representativeBox");
        representativeBox.replaceChildren();
        if (representative) {
            const item = createPhotoItem(representative, removeRepresentative);
            item.classList.add("large");
            representativeBox.append(item);
        }
        byId("representativeDrop").hidden = representative !== null;

        byId("photoBox").replaceChildren(...photoList.map(photo => {
            const item = createPhotoItem(photo, () => removePhoto(photo));
            const promoteButton = document.createElement("button");
            promoteButton.type = "button";
            promoteButton.className = "post-photo-promote";
            promoteButton.textContent = "대표로";
            promoteButton.addEventListener("click", () => promote(photo));
            item.append(promoteButton);
            return item;
        }));
        byId("photoCount").textContent = photoList.length;
    }

    function connectDrop(dropId, inputId, onFiles) {
        const drop = byId(dropId);
        const input = byId(inputId);

        input.addEventListener("change", () => {
            const fileList = [...input.files];
            input.value = "";   // 같은 사진을 지웠다가 다시 골라도 동작하도록 비움
            if (fileList.length > 0) {
                onFiles(fileList);
            }
        });
        drop.addEventListener("dragover", (event) => {
            event.preventDefault();
            drop.classList.add("dragover");
        });
        drop.addEventListener("dragleave", () => drop.classList.remove("dragover"));
        drop.addEventListener("drop", (event) => {
            event.preventDefault();
            drop.classList.remove("dragover");
            if (event.dataTransfer.files.length > 0) {
                onFiles([...event.dataTransfer.files]);
            }
        });
    }

    connectDrop("representativeDrop", "representativeInput", (fileList) => setRepresentative(fileList[0]));
    connectDrop("photoDrop", "photoInput", addPhotos);

    /* ---------- 해시태그 ---------- */

    const hashtagInput = byId("hashtagInput");
    let hashtagList = [...document.querySelectorAll("#hashtagList li")].map(item => item.dataset.tag);

    function renderHashtags() {
        byId("hashtagList").replaceChildren(...hashtagList.map(tag => {
            const item = document.createElement("li");
            item.className = "post-tag";
            item.textContent = "#" + tag;

            const removeButton = document.createElement("button");
            removeButton.type = "button";
            removeButton.textContent = "×";
            removeButton.setAttribute("aria-label", tag + " 태그 삭제");
            removeButton.addEventListener("click", () => {
                hashtagList = hashtagList.filter(other => other !== tag);
                renderHashtags();
            });
            item.append(removeButton);
            return item;
        }));
    }

    // 서버와 같은 규칙 : # 제거, 소문자, 중복 제외
    function addHashtag() {
        const tag = hashtagInput.value.replaceAll("#", "").trim().toLowerCase();
        if (tag.length > 50) {
            FieldMsg.show("hashtagInput", "해시태그는 50자 이하로 입력해 주세요.");
            return false;
        }
        if (tag && !hashtagList.includes(tag)) {
            hashtagList.push(tag);
            renderHashtags();
        }
        hashtagInput.value = "";
        FieldMsg.clear("hashtagInput");
        return true;
    }

    hashtagInput.addEventListener("keydown", (event) => {
        // isComposing : 한글을 조합하는 중에 누른 Enter는 무시
        if (event.key === "Enter") {
            event.preventDefault();
            if (!event.isComposing) {
                addHashtag();
            }
        }
    });

    /* ---------- 검증 ---------- */

    function checkCoordinates() {
        if (byId("latitude").validity.badInput || byId("longitude").validity.badInput) {
            return "위도와 경도는 숫자로 입력해 주세요.";
        }
        const latitude = valueOf("latitude");
        const longitude = valueOf("longitude");
        if (!latitude && !longitude) {
            return "";
        }
        if (!latitude || !longitude) {
            return "위도와 경도를 모두 입력해 주세요.";
        }
        if (Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
            return "위도는 -90~90, 경도는 -180~180 사이로 입력해 주세요.";
        }
        return "";
    }

    function checkIso() {
        const iso = Number(valueOf("iso"));
        const invalid = byId("iso").validity.badInput
            || (valueOf("iso") !== "" && (!Number.isInteger(iso) || iso < 1 || iso > MAX_ISO));
        return invalid ? "ISO는 0보다 큰 숫자로 입력해 주세요." : "";
    }

    function checkPhotos() {
        if (!representative) {
            return "대표 사진을 올려 주세요.";
        }
        const totalSize = [representative, ...photoList]
            .reduce((sum, photo) => sum + (photo.file?.size ?? 0), 0);
        return totalSize > MAX_TOTAL_SIZE ? "사진은 한 번에 모두 합쳐 50MB까지 올릴 수 있습니다." : "";
    }

    function validate() {
        const messages = {
            photo: checkPhotos(),
            title: valueOf("title") ? "" : "제목을 입력해 주세요.",
            content: valueOf("content") ? "" : "설명을 입력해 주세요.",
            shootingLocationAddress: valueOf("shootingLocationAddress") ? "" : "촬영 장소를 입력해 주세요.",
            latitude: checkCoordinates(),
            shootingDay: valueOf("shootingDay") && valueOf("shootingTime") ? "" : "촬영 날짜와 시각을 입력해 주세요.",
            iso: checkIso()
        };
        Object.entries(messages).forEach(([id, message]) => {
            FieldMsg.show(id, message, message ? "error" : "");
        });

        const firstError = Object.keys(messages).find(id => messages[id]);
        if (firstError) {
            byId(firstError + "Msg").scrollIntoView({behavior: "smooth", block: "center"});
        }
        return !firstError;
    }

    /* ---------- 등록 · 수정 ---------- */

    function showFormError(message) {
        byId("formError").textContent = message;
        byId("formError").hidden = !message;
    }

    function createFormData() {
        const numberOrNull = (id) => valueOf(id) === "" ? null : Number(valueOf(id));
        const request = {
            title: valueOf("title"),
            content: valueOf("content"),
            visibility: form.elements.visibility.value,
            shootingLocationAddress: valueOf("shootingLocationAddress"),
            latitude: numberOrNull("latitude"),
            longitude: numberOrNull("longitude"),
            shootingDate: `${valueOf("shootingDay")}T${valueOf("shootingTime")}`,
            hashtagList,
            // 빈칸은 null로 보내야 서버가 "입력 안 함"으로 처리함
            camera: valueOf("camera") || null,
            lens: valueOf("lens") || null,
            iso: numberOrNull("iso"),
            aperture: valueOf("aperture") || null,
            shutterSpeed: valueOf("shutterSpeed") || null,
            focalLength: valueOf("focalLength") || null
        };
        if (postId) {
            request.deletePhotoIdList = deletePhotoIdList;
            request.representativePhotoId = representative.photoId ?? null;     // 새 사진이 대표면 null
        }

        const formData = new FormData();
        formData.append("request", new Blob([JSON.stringify(request)], {type: "application/json"}));
        if (representative.file) {
            formData.append("representativePhoto", representative.file);
        }
        photoList.filter(photo => photo.file).forEach(photo => formData.append("photoList", photo.file));
        return formData;
    }

    // 공통 Api는 JSON 전용이라 사진을 보내는 요청만 따로 둠
    async function sendPost() {
        const url = postId ? `/api/posts/${postId}` : "/api/posts";
        let response;
        try {
            response = await fetch(url, {method: postId ? "PUT" : "POST", body: createFormData()});
        } catch (e) {
            throw new ApiError(0, null, "서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.");
        }
        const data = await response.json().catch(() => null);
        if (!response.ok) {
            throw new ApiError(response.status, data?.code ?? null, data?.message || "저장하지 못했습니다. 다시 시도해 주세요.");
        }
        return postId ?? data.postId;
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        showFormError("");
        const hashtagValid = addHashtag();  // Enter를 누르지 않은 태그도 함께 저장
        if (!validate() || !hashtagValid) {
            return;
        }

        const submitButton = byId("submitButton");
        submitButton.disabled = true;
        try {
            location.replace("/posts/" + await sendPost());
        } catch (err) {
            // 입력한 내용이 사라지지 않도록 화면은 그대로 둠
            showFormError(err.status === 401
                ? "로그인이 만료되었습니다. 새 탭에서 로그인한 뒤 다시 눌러 주세요."
                : err.message);
            submitButton.disabled = false;
        }
    });

    /* ---------- 삭제 (수정 화면) ---------- */

    if (postId) {
        const deleteDialog = byId("deleteDialog");
        byId("deleteOpenButton").addEventListener("click", () => deleteDialog.showModal());
        byId("deleteCloseButton").addEventListener("click", () => deleteDialog.close());
        byId("deleteButton").addEventListener("click", async () => {
            byId("deleteButton").disabled = true;
            try {
                await Api.delete(`/api/posts/${postId}`);
                location.replace("/posts");
            } catch (err) {
                byId("deleteError").textContent = err.message;
                byId("deleteButton").disabled = false;
            }
        });
    }

    renderPhotos();
    renderHashtags();
})();
