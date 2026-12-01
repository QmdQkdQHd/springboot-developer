async function request(url, method, body) {
    const token = document.querySelector('meta[name="_csrf"]').content;
    const headerName = document.querySelector('meta[name="_csrf_header"]').content;
    const headers = { [headerName]: token };
    if (body !== undefined) headers["Content-Type"] = "application/json";

    const response = await fetch(url, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body)
    });
    if (response.redirected) {
        window.location.assign(response.url);
        return false;
    }
    if (!response.ok) throw new Error("요청을 처리하지 못했습니다 (" + response.status + ").");
    return true;
}

const form = document.querySelector("#article-form");
if (form) {
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const {id, api, list} = form.dataset;
        const data = new FormData(form);
        const body = {title: data.get("title"), content: data.get("content")};
        const button = form.querySelector("button[type=submit]");
        button.disabled = true;
        try {
            const saved = await request(id ? api + "/" + id : api, id ? "PUT" : "POST", body);
            if (saved) window.location.assign(list);
        } catch (error) {
            document.querySelector("#error").textContent = error.message;
        } finally {
            button.disabled = false;
        }
    });
}

const remove = document.querySelector("#delete-btn");
if (remove) {
    remove.addEventListener("click", async () => {
        if (!window.confirm("이 글을 삭제할까요?")) return;
        remove.disabled = true;
        try {
            if (await request(remove.dataset.endpoint, "DELETE")) {
                window.location.assign(remove.dataset.list);
            }
        } catch (error) {
            document.querySelector("#error").textContent = error.message;
        } finally {
            remove.disabled = false;
        }
    });
}
